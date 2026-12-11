package com.marrowbyteale.config;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * No secret lives in git (design §6.8): in every {@code application*.yml}, a key ending in {@code password} or
 * {@code secret} is empty or an environment placeholder with no default, such as {@code ${MARROWBYTEALE_DB_PASSWORD}}
 * or {@code ${MARROWBYTEALE_JWT_SECRET:}}.
 */
class ConfigFilesTest {

    private static final Pattern SECRET_KEY =
            Pattern.compile("^\\s*-?\\s*([A-Za-z0-9_.-]*(?:password|secret))\\s*:\\s*(.*)$", Pattern.CASE_INSENSITIVE);
    private static final Pattern PLACEHOLDER = Pattern.compile("^\\$\\{[A-Z0-9_]+:?}$");

    @Test
    void secretKeysHoldOnlyEnvironmentPlaceholders() throws IOException {
        List<Path> files = new ArrayList<>();
        for (String folder : List.of("src/main/resources", "src/test/resources")) {
            try (Stream<Path> listing = Files.list(Path.of(folder))) {
                listing.filter(p -> p.getFileName().toString().matches("application.*\\.ya?ml")).forEach(files::add);
            }
        }
        assertThat(files).as("configuration files found").isNotEmpty();
        List<String> literals = new ArrayList<>();
        int secretKeys = 0;
        for (Path file : files) {
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            for (int i = 0; i < lines.size(); i++) {
                Matcher matcher = SECRET_KEY.matcher(lines.get(i));
                if (!matcher.matches()) {
                    continue;
                }
                secretKeys++;
                String value = matcher.group(2).replaceFirst("\\s+#.*$", "").strip();
                if (value.length() >= 2 && (value.startsWith("\"") || value.startsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                if (!value.isEmpty() && !PLACEHOLDER.matcher(value).matches()) {
                    literals.add(file + ":" + (i + 1) + ": " + matcher.group(1));
                }
            }
        }
        assertThat(secretKeys).as("password and secret keys checked").isPositive();
        assertThat(literals).as("keys with a literal secret").isEmpty();
    }
}
