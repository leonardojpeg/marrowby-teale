package com.marrowbyteale.support;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.marrowbyteale.account.User;
import com.marrowbyteale.account.UserRepository;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

/** Small helpers for integration tests that talk to the API through MockMvc. */
public final class TestApi {

    public static final String PASSWORD = "correct horse battery";

    private TestApi() {
    }

    /** A fresh name that fits the username rules: 3 letters and 8 hex digits. */
    public static String uniqueName(String prefix) {
        return prefix + "_" + UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    public static String registrationJson(String username) {
        return """
                {"username":"%s","email":"%s@example.test","password":"%s","characterSprite":"SPRITE_2",
                 "ageConfirmed":true,"termsAccepted":true}""".formatted(username, username, PASSWORD);
    }

    /** Registers a new player and returns its Bearer token. */
    public static String registerPlayer(MockMvc mvc, String username) throws Exception {
        String body = mvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON)
                        .content(registrationJson(username)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    public static String login(MockMvc mvc, String email, String password) throws Exception {
        String body = mvc.perform(post("/api/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s\",\"password\":\"%s\"}".formatted(email, password)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.accessToken");
    }

    /** Creates an admin directly in the database (no public route can) and logs in as it. */
    public static String adminToken(MockMvc mvc, UserRepository users, PasswordEncoder encoder) throws Exception {
        String name = uniqueName("adm");
        users.save(User.admin(name + "@example.test", name, encoder.encode(PASSWORD), Instant.now()));
        return login(mvc, name + "@example.test", PASSWORD);
    }

    public static String bearer(String token) {
        return "Bearer " + token;
    }
}
