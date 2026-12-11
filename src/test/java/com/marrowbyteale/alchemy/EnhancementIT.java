package com.marrowbyteale.alchemy;

import static com.marrowbyteale.support.TestApi.bearer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.marrowbyteale.account.User;
import com.marrowbyteale.account.UserRepository;
import com.marrowbyteale.support.TestApi;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The enhancement of design §12.2 against MySQL: the quote matches the odds calculator, every refusal changes
 * nothing, and an attempt spends its materials and writes one history row whatever the outcome.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EnhancementIT {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JdbcTemplate jdbc;
    @Autowired
    private OddsCalculator odds;

    private record Alchemist(String token, long userId, long keyboardId) {
    }

    private Alchemist alchemist(boolean unlocked, int beans) throws Exception {
        String name = TestApi.uniqueName("alc");
        String token = TestApi.registerPlayer(mvc, name);
        long userId = users.findByUsernameKey(User.usernameKey(name)).orElseThrow().getId();
        jdbc.update("UPDATE player_profiles SET alchemy_unlocked = ?, coffee_beans = ?, lucky_commits = 1,"
                + " rubber_ducks = 1 WHERE user_id = ?", unlocked, beans, userId);
        long keyboard = jdbc.queryForObject("SELECT id FROM owned_desk_items WHERE owner_id = ?", Long.class, userId);
        return new Alchemist(token, userId, keyboard);
    }

    private ResultActions quote(Alchemist a, String query) throws Exception {
        return mvc.perform(get("/api/me/enhancement-quote?ownedItemId=" + a.keyboardId() + query)
                .header(HttpHeaders.AUTHORIZATION, bearer(a.token())));
    }

    private ResultActions enhance(Alchemist a, String extra, int expectedChance) throws Exception {
        return mvc.perform(post("/api/me/enhancements").header(HttpHeaders.AUTHORIZATION, bearer(a.token()))
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"ownedItemId\":%d,\"expectedChanceBasisPoints\":%d%s}"
                        .formatted(a.keyboardId(), expectedChance, extra)));
    }

    private JsonNode wallet(Alchemist a) throws Exception {
        return JSON.readTree(mvc.perform(get("/api/me/inventory").header(HttpHeaders.AUTHORIZATION, bearer(a.token())))
                .andReturn().getResponse().getContentAsString()).get("wallet");
    }

    @Test
    void lockedAlchemyIs403() throws Exception {
        Alchemist a = alchemist(false, 10);
        quote(a, "").andExpect(status().isForbidden()).andExpect(jsonPath("$.code").value("ALCHEMY_LOCKED"));
        enhance(a, "", 9500).andExpect(status().isForbidden());
    }

    @Test
    void theQuoteIsTheOddsCalculatorsChance() throws Exception {
        Alchemist a = alchemist(true, 10);
        jdbc.update("UPDATE player_profiles SET failstacks = 4 WHERE user_id = ?", a.userId());
        quote(a, "&useLuckyCommit=true")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.currentLevel").value(0))
                .andExpect(jsonPath("$.targetLevel").value(1))
                .andExpect(jsonPath("$.chanceBasisPoints").value(odds.chanceBasisPoints(1, 4, true)))
                .andExpect(jsonPath("$.coffeeBeans").value(1))
                .andExpect(jsonPath("$.failureBand").value("KEPT"))
                .andExpect(jsonPath("$.affordable").value(true))
                .andExpect(jsonPath("$.fullRollRequired").value(false));
        quote(a, "&useRubberDuck=true")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DUCK_NOT_APPLICABLE"));
        quote(a, "&useLuckyCommit=maybe").andExpect(status().isBadRequest());
    }

    @Test
    void refusalsSpendNothing() throws Exception {
        Alchemist a = alchemist(true, 0);
        enhance(a, "", 9500)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("INSUFFICIENT_MATERIALS"));
        jdbc.update("UPDATE player_profiles SET coffee_beans = 5 WHERE user_id = ?", a.userId());
        enhance(a, "", 1234)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CHANCE_CHANGED"))
                .andExpect(jsonPath("$.currentChanceBasisPoints").value(9500));
        enhance(a, ",\"useRubberDuck\":true", 9500)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("DUCK_NOT_APPLICABLE"));
        JsonNode wallet = wallet(a);
        assertThat(wallet.get("coffeeBeans").asInt()).isEqualTo(5);
        assertThat(wallet.get("luckyCommits").asInt()).isEqualTo(1);
        assertThat(jdbc.queryForObject("SELECT COUNT(*) FROM enhancement_attempts WHERE player_id = ?", Integer.class,
                a.userId())).isZero();
    }

    @Test
    void anAttemptSpendsItsMaterialsAndIsRecorded() throws Exception {
        Alchemist a = alchemist(true, 5);
        JsonNode result = JSON.readTree(enhance(a, ",\"useLuckyCommit\":true", odds.chanceBasisPoints(1, 0, true))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/me/enhancements/")))
                .andExpect(jsonPath("$.item.levelBefore").value(0))
                .andExpect(jsonPath("$.materialsUsed.coffeeBeans").value(1))
                .andExpect(jsonPath("$.materialsUsed.luckyCommit").value(true))
                .andExpect(jsonPath("$.presentation.fullRollRequired").value(false))
                .andExpect(jsonPath("$.wallet.coffeeBeans").value(4))
                .andExpect(jsonPath("$.wallet.luckyCommits").value(0))
                .andReturn().getResponse().getContentAsString());
        String outcome = result.get("outcome").asString();
        assertThat(outcome).isIn("SUCCESS", "FAILED_KEPT");
        assertThat(result.get("item").get("levelAfter").asInt()).isEqualTo("SUCCESS".equals(outcome) ? 1 : 0);
        assertThat(result.get("failstacksAfter").asInt()).isEqualTo("SUCCESS".equals(outcome) ? 0 : 1);
        long attemptId = result.get("attemptId").asLong();
        mvc.perform(get("/api/me/enhancements").header(HttpHeaders.AUTHORIZATION, bearer(a.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItems").value(1))
                .andExpect(jsonPath("$.items[0].id").value(attemptId))
                .andExpect(jsonPath("$.items[0].outcome").value(outcome));
        mvc.perform(get("/api/me/enhancements/" + attemptId).header(HttpHeaders.AUTHORIZATION, bearer(a.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.outcome").value(outcome));
        Alchemist other = alchemist(true, 5);
        mvc.perform(get("/api/me/enhancements/" + attemptId).header(HttpHeaders.AUTHORIZATION, bearer(other.token())))
                .andExpect(status().isNotFound());
    }

    @Test
    void maxLevelAndDestroyedItems() throws Exception {
        Alchemist a = alchemist(true, 50);
        jdbc.update("UPDATE owned_desk_items SET enhancement_level = 15, level_reached_at = NOW(6) WHERE id = ?",
                a.keyboardId());
        quote(a, "").andExpect(status().isConflict()).andExpect(jsonPath("$.code").value("MAX_LEVEL"));
        jdbc.update("UPDATE owned_desk_items SET enhancement_level = 11, destroyed_at = NOW(6) WHERE id = ?",
                a.keyboardId());
        quote(a, "").andExpect(status().isNotFound());
        enhance(a, "", 1500).andExpect(status().isNotFound());
    }

    @Test
    void theLeaderboardRanksTheBestItemAndShowsTheViewersRank() throws Exception {
        Alchemist a = alchemist(true, 5);
        jdbc.update("UPDATE owned_desk_items SET enhancement_level = 14, level_reached_at = NOW(6) WHERE id = ?",
                a.keyboardId());
        mvc.perform(get("/api/leaderboards/alchemy").header(HttpHeaders.AUTHORIZATION, bearer(a.token())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.me.level").value(14))
                .andExpect(jsonPath("$.entries[0].level").isNumber());
        String admin = TestApi.adminToken(mvc, users, passwordEncoder);
        mvc.perform(get("/api/leaderboards/alchemy").header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.me").doesNotExist());
        mvc.perform(get("/api/leaderboards/alchemy")).andExpect(status().isUnauthorized());
    }
}
