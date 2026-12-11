package com.marrowbyteale.bruno;

import static org.assertj.core.api.Assertions.assertThat;

import com.marrowbyteale.security.RouteCatalog;
import com.marrowbyteale.security.RouteCatalog.Route;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * The Bruno collection covers every route of {@link RouteCatalog} (design §24.4), and its deletions only ever use
 * ids that the run itself created and stored as runtime variables, so a run can never delete seeded content.
 */
class BrunoCoverageTest {

    private static final Path COLLECTION = Path.of("bruno", "marrowby-teale");
    private static final Pattern REQUEST_BLOCK =
            Pattern.compile("^(get|post|put|patch|delete) \\{\\s*\\n\\s*url: (\\S+)", Pattern.MULTILINE);
    private static final Pattern VARIABLE = Pattern.compile("\\{\\{([A-Za-z0-9_.]+)}}");
    private static final String BASE_URL = "{{baseUrl}}";

    private static final List<BrunoRequest> REQUESTS = new ArrayList<>();
    private static final Set<String> ENVIRONMENT_VARIABLES = new HashSet<>();

    record BrunoRequest(Path file, String method, String path) {
    }

    @BeforeAll
    static void readCollection() throws IOException {
        try (Stream<Path> files = Files.walk(COLLECTION)) {
            for (Path file : files.filter(p -> p.toString().endsWith(".bru")).toList()) {
                String text = Files.readString(file, StandardCharsets.UTF_8);
                if (file.getParent().getFileName().toString().equals("environments")) {
                    Matcher vars = Pattern.compile("^\\s+([A-Za-z0-9_]+):", Pattern.MULTILINE).matcher(text);
                    while (vars.find()) {
                        ENVIRONMENT_VARIABLES.add(vars.group(1));
                    }
                    continue;
                }
                Matcher request = REQUEST_BLOCK.matcher(text);
                if (request.find()) {
                    String url = request.group(2);
                    assertThat(url).as("%s starts with %s", file, BASE_URL).startsWith(BASE_URL);
                    String path = url.substring(BASE_URL.length()).replaceFirst("\\?.*$", "");
                    REQUESTS.add(new BrunoRequest(file, request.group(1).toUpperCase(Locale.ROOT), path));
                }
            }
        }
    }

    @Test
    void everyCataloguedRouteHasARequest() {
        assertThat(REQUESTS).as("Bruno requests found").isNotEmpty();
        List<String> missing = RouteCatalog.ROUTES.stream()
                .filter(route -> REQUESTS.stream().noneMatch(request -> matches(route, request)))
                .map(Route::toString)
                .toList();
        assertThat(missing).as("routes without a Bruno request").isEmpty();
    }

    @Test
    void everyRequestCallsACataloguedRouteOrTheHealthCheck() {
        List<String> unknown = REQUESTS.stream()
                .filter(request -> !request.path().equals("/health") && !request.path().equals("/api/whatever"))
                .filter(request -> RouteCatalog.ROUTES.stream().noneMatch(route -> matches(route, request)))
                .map(request -> request.file() + ": " + request.method() + " " + request.path())
                .toList();
        assertThat(unknown).as("requests to routes the catalogue does not know").isEmpty();
    }

    @Test
    void deletionsUseOnlyRuntimeIds() {
        List<BrunoRequest> deletions = REQUESTS.stream().filter(r -> r.method().equals("DELETE")).toList();
        assertThat(deletions).isNotEmpty();
        for (BrunoRequest deletion : deletions) {
            String last = deletion.path().substring(deletion.path().lastIndexOf('/') + 1);
            Matcher variable = VARIABLE.matcher(last);
            assertThat(variable.matches()).as("%s deletes {{runtimeVariable}}, not a literal id", deletion.file())
                    .isTrue();
            assertThat(ENVIRONMENT_VARIABLES).as("%s: the id is not an environment variable", deletion.file())
                    .doesNotContain(variable.group(1));
        }
    }

    private static boolean matches(Route route, BrunoRequest request) {
        if (!route.method().equals(request.method())) {
            return false;
        }
        String[] patternSegments = route.pattern().split("/");
        String[] pathSegments = request.path().split("/");
        if (patternSegments.length != pathSegments.length) {
            return false;
        }
        for (int i = 0; i < patternSegments.length; i++) {
            boolean variableSegment = patternSegments[i].startsWith("{") && patternSegments[i].endsWith("}");
            if (!variableSegment && !patternSegments[i].equals(pathSegments[i])) {
                return false;
            }
        }
        return true;
    }
}
