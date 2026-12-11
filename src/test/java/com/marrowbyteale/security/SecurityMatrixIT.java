package com.marrowbyteale.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;

import com.jayway.jsonpath.JsonPath;
import com.marrowbyteale.account.User;
import com.marrowbyteale.account.UserRepository;
import com.marrowbyteale.security.RouteCatalog.Access;
import com.marrowbyteale.security.RouteCatalog.Route;
import com.marrowbyteale.support.TestApi;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

/**
 * The per-role authorization matrix of design §24.3 over every API route: who gets 401, who gets 403, and that a
 * token which is expired, signed with another key or belongs to a disabled account never gets through. Path ids
 * point at rows that do not exist, so an allowed call ends in 400 or 404 and never changes the seeded content.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SecurityMatrixIT {

    private static final String MISSING_ID = "999999999";

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JwtEncoder jwtEncoder;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    @Qualifier("requestMappingHandlerMapping")
    private RequestMappingHandlerMapping handlerMapping;

    private String player;
    private String admin;
    private String expired;
    private String wronglySigned;
    private String disabled;

    @BeforeAll
    void issueTokens() throws Exception {
        String playerName = TestApi.uniqueName("sec");
        player = TestApi.registerPlayer(mvc, playerName);
        admin = TestApi.adminToken(mvc, users, passwordEncoder);
        long playerId = users.findByUsernameKey(User.usernameKey(playerName)).orElseThrow().getId();
        Instant now = Instant.now();
        expired = sign(jwtEncoder, playerId, now.minus(2, ChronoUnit.HOURS), now.minus(1, ChronoUnit.HOURS));
        byte[] otherKey = new byte[32];
        new SecureRandom().nextBytes(otherKey);
        JwtEncoder otherEncoder = NimbusJwtEncoder.withSecretKey(new SecretKeySpec(otherKey, "HmacSHA256"))
                .algorithm(MacAlgorithm.HS256).build();
        wronglySigned = sign(otherEncoder, playerId, now, now.plus(1, ChronoUnit.HOURS));
        String disabledName = TestApi.uniqueName("off");
        disabled = TestApi.registerPlayer(mvc, disabledName);
        long disabledId = users.findByUsernameKey(User.usernameKey(disabledName)).orElseThrow().getId();
        jdbc.update("UPDATE users SET enabled = FALSE WHERE id = ?", disabledId);
    }

    private static String sign(JwtEncoder encoder, long userId, Instant issuedAt, Instant expiresAt) {
        JwtClaimsSet claims = JwtClaimsSet.builder().issuer(JwtConfig.ISSUER).subject(Long.toString(userId))
                .issuedAt(issuedAt).expiresAt(expiresAt).build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).type("JWT").build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    @Test
    void theCatalogueListsExactlyTheApplicationsApiRoutes() {
        Set<String> mapped = new TreeSet<>();
        for (RequestMappingInfo info : handlerMapping.getHandlerMethods().keySet()) {
            Set<HttpMethod> methods = new HashSet<>();
            info.getMethodsCondition().getMethods().forEach(m -> methods.add(HttpMethod.valueOf(m.name())));
            for (String pattern : info.getPatternValues()) {
                if (!pattern.startsWith("/api/")) {
                    continue;
                }
                assertThat(methods).as("%s declares its HTTP method", pattern).isNotEmpty();
                methods.forEach(method -> mapped.add(method.name() + " " + pattern));
            }
        }
        Set<String> catalogued = new TreeSet<>(RouteCatalog.ROUTES.stream().map(Route::toString).toList());
        assertThat(catalogued).as("RouteCatalog has no duplicates").hasSize(RouteCatalog.ROUTES.size());
        assertThat(mapped).as("controller mappings == RouteCatalog").isEqualTo(catalogued);
    }

    static Stream<Route> routes() {
        return RouteCatalog.ROUTES.stream();
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("routes")
    void eachRoleGetsWhatTheCatalogueSays(Route route) throws Exception {
        boolean open = route.access() == Access.PUBLIC;
        MockHttpServletResponse anonymous = call(route, null);
        if (open) {
            assertAllowed(route, "anonymous", anonymous);
        } else {
            assertStatus(route, "anonymous", anonymous, 401, "UNAUTHENTICATED");
        }
        for (String[] bad : List.of(new String[] {"expired", expired}, new String[] {"wrongly signed", wronglySigned},
                new String[] {"disabled account", disabled})) {
            MockHttpServletResponse response = call(route, bad[1]);
            if (open) {
                assertAllowed(route, bad[0], response);
            } else {
                assertStatus(route, bad[0], response, 401, "UNAUTHENTICATED");
            }
        }
        MockHttpServletResponse asPlayer = call(route, player);
        if (route.access() == Access.ADMIN) {
            assertStatus(route, "player", asPlayer, 403, "FORBIDDEN");
        } else {
            assertAllowed(route, "player", asPlayer);
        }
        MockHttpServletResponse asAdmin = call(route, admin);
        if (route.access() == Access.PLAYER) {
            assertStatus(route, "admin", asAdmin, 403, "FORBIDDEN");
        } else {
            assertAllowed(route, "admin", asAdmin);
        }
    }

    @Test
    void anUnlistedApiRouteIsDeniedToEveryone() throws Exception {
        assertThat(mvc.perform(get("/api/whatever")).andReturn().getResponse().getStatus()).isEqualTo(401);
        assertThat(mvc.perform(get("/api/whatever").header(HttpHeaders.AUTHORIZATION, TestApi.bearer(player)))
                .andReturn().getResponse().getStatus()).isEqualTo(403);
        assertThat(mvc.perform(get("/api/whatever").header(HttpHeaders.AUTHORIZATION, TestApi.bearer(admin)))
                .andReturn().getResponse().getStatus()).isEqualTo(403);
    }

    private MockHttpServletResponse call(Route route, String token) throws Exception {
        String path = route.pattern().replace("{username}", "nobody_here").replaceAll("\\{[^}]+}", MISSING_ID);
        MockHttpServletRequestBuilder builder = request(HttpMethod.valueOf(route.method()), path);
        if (!route.method().equals("GET") && !route.method().equals("DELETE")) {
            builder.contentType(MediaType.APPLICATION_JSON).content("{}");
        }
        if (token != null) {
            builder.header(HttpHeaders.AUTHORIZATION, TestApi.bearer(token));
        }
        return mvc.perform(builder).andReturn().getResponse();
    }

    private static void assertAllowed(Route route, String caller, MockHttpServletResponse response) {
        assertThat(response.getStatus()).as("%s as %s", route, caller).isNotIn(401, 403);
    }

    private static void assertStatus(Route route, String caller, MockHttpServletResponse response, int status,
            String code) throws Exception {
        assertThat(response.getStatus()).as("%s as %s", route, caller).isEqualTo(status);
        String body = response.getContentAsString();
        assertThat((String) JsonPath.read(body, "$.code")).as("%s as %s: code", route, caller).isEqualTo(code);
    }
}
