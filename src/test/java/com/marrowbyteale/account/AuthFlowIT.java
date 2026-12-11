package com.marrowbyteale.account;

import static com.marrowbyteale.support.TestApi.bearer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.marrowbyteale.support.TestApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Registration, login, Bearer authentication and the first role rule, end to end against MySQL. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthFlowIT {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void registerLoginAndReadMe() throws Exception {
        String name = TestApi.uniqueName("reg");
        mvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON).content(TestApi.registrationJson(name)))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "/api/players/" + name))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.me.role").value("PLAYER"))
                .andExpect(jsonPath("$.me.player.wallet.storyPoints").value(100))
                .andExpect(jsonPath("$.me.player.level").value(1));

        String token = TestApi.login(mvc, "  " + name.toUpperCase() + "@EXAMPLE.test", TestApi.PASSWORD);

        mvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(name))
                .andExpect(jsonPath("$.email").value(name + "@example.test"));

        mvc.perform(get("/api/me/inventory").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.wallet.storyPoints").value(100))
                .andExpect(jsonPath("$.items.length()").value(1))
                .andExpect(jsonPath("$.items[0].slot").value("KEYBOARD"))
                .andExpect(jsonPath("$.items[0].level").value(0))
                .andExpect(jsonPath("$.items[0].equipped").value(true));
    }

    @Test
    void meWithoutATokenIs401WithWwwAuthenticate() throws Exception {
        mvc.perform(get("/api/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, startsWith("Bearer")))
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void aTamperedTokenIs401() throws Exception {
        String token = TestApi.registerPlayer(mvc, TestApi.uniqueName("tmp"));
        // Change the signature's first character: the last one carries two unused bits, so swapping it for a
        // neighbour (A for B) can leave the decoded signature unchanged and the test passing a valid token.
        int at = token.lastIndexOf('.') + 1;
        char first = token.charAt(at);
        String tampered = token.substring(0, at) + (first == 'A' ? 'Q' : 'A') + token.substring(at + 1);

        mvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, bearer(tampered)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
    }

    @Test
    void duplicateEmailOrUsernameIs409() throws Exception {
        String name = TestApi.uniqueName("dup");
        TestApi.registerPlayer(mvc, name);

        mvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON).content(TestApi.registrationJson(name)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("EMAIL_TAKEN"));

        String sameNameOtherEmail = TestApi.registrationJson(name.toUpperCase())
                .replace(name.toUpperCase() + "@", "other_" + name + "@");
        mvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON).content(sameNameOtherEmail))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("USERNAME_TAKEN"));
    }

    @Test
    void invalidRegistrationIs400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"a\",\"email\":\"nope\",\"password\":\"short\",\"characterSprite\":\"SPRITE_1\","
                                + "\"ageConfirmed\":false,\"termsAccepted\":true}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(4));
    }

    @Test
    void aRoleFieldInTheBodyStillCreatesAPlayer() throws Exception {
        String name = TestApi.uniqueName("rol");
        String body = TestApi.registrationJson(name).replace("{", "{\"role\":\"ADMIN\",");
        mvc.perform(post("/api/players").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.me.role").value("PLAYER"));

        assertThat(users.findByUsernameKey(name).orElseThrow().getRole()).isEqualTo(Role.PLAYER);
    }

    @Test
    void wrongPasswordIs401InvalidCredentials() throws Exception {
        String name = TestApi.uniqueName("pwd");
        TestApi.registerPlayer(mvc, name);

        mvc.perform(post("/api/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"%s@example.test\",\"password\":\"wrong password\"}".formatted(name)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
        mvc.perform(post("/api/sessions").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody_%s@example.test\",\"password\":\"wrong password\"}".formatted(name)))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("INVALID_CREDENTIALS"));
    }

    @Test
    void aPlayerTokenOnAnAdminRouteIs403() throws Exception {
        String token = TestApi.registerPlayer(mvc, TestApi.uniqueName("ply"));

        mvc.perform(get("/api/admin/chapters").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void anAdminSeesMeWithoutAPlayerBlock() throws Exception {
        String token = TestApi.adminToken(mvc, users, passwordEncoder);

        mvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"))
                .andExpect(jsonPath("$.player").isEmpty());
    }

    @Test
    void publicProfileIsOpenAndUnknownNamesAre404() throws Exception {
        String name = TestApi.uniqueName("pub");
        TestApi.registerPlayer(mvc, name);

        mvc.perform(get("/api/players/" + name.toUpperCase()).header(HttpHeaders.AUTHORIZATION, "Bearer stale"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(name))
                .andExpect(jsonPath("$.levelLabel").value("Lv 1"))
                .andExpect(jsonPath("$.titleLine").value("Intern"));
        mvc.perform(get("/api/players/nobody_" + name.substring(4)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void unlistedApiRoutesAreDenied() throws Exception {
        String token = TestApi.registerPlayer(mvc, TestApi.uniqueName("dny"));

        mvc.perform(get("/api/unknown").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/unknown"))
                .andExpect(status().isUnauthorized());
    }
}
