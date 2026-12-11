package com.marrowbyteale.learning;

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
import com.marrowbyteale.player.PlayerProfile;
import com.marrowbyteale.player.PlayerProfileRepository;
import com.marrowbyteale.progression.LevelCurve;
import com.marrowbyteale.support.AnswerKeys;
import com.marrowbyteale.support.TestApi;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * A lesson played through the API against MySQL (design §9.2–§9.7): the server grades every answer, pays XP, levels
 * and the first-pass rewards, unlocks alchemy and the next lesson, and refuses the wrong challenge, someone else's run
 * and a locked lesson.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class RunFlowIT {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private PlayerProfileRepository profiles;

    private JsonNode call(ResultActions actions) throws Exception {
        return JSON.readTree(actions.andReturn().getResponse().getContentAsString());
    }

    private JsonNode roadmap(String token) throws Exception {
        return call(mvc.perform(get("/api/me/roadmap").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk()));
    }

    private ResultActions start(String token, long lessonId) throws Exception {
        return mvc.perform(post("/api/me/runs").header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content("{\"lessonId\":" + lessonId + "}"));
    }

    private ResultActions answer(String token, long runId, JsonNode view, Map<String, Object> answer)
            throws Exception {
        String body = JSON.writeValueAsString(Map.of("challengeId", view.get("challengeId").asLong(),
                "contentVersion", view.get("contentVersion").asInt(), "answer", answer));
        return mvc.perform(post("/api/me/runs/" + runId + "/answers").header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private JsonNode adminView(String admin, long challengeId) throws Exception {
        return call(mvc.perform(get("/api/admin/challenges/" + challengeId)
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))).andExpect(status().isOk()));
    }

    @Test
    void playingTheFirstLessonCorrectlyPassesItAndPays() throws Exception {
        String admin = TestApi.adminToken(mvc, users, passwordEncoder);
        String playerName = TestApi.uniqueName("run");
        String player = TestApi.registerPlayer(mvc, playerName);
        JsonNode chapters = roadmap(player).get("chapters");
        JsonNode first = chapters.get(0).get("lessons").get(0);
        JsonNode second = chapters.get(0).get("lessons").get(1);
        assertThat(first.get("slug").asString()).isEqualTo("hello-checkout");
        assertThat(first.get("state").asString()).isEqualTo("AVAILABLE");
        assertThat(second.get("state").asString()).isEqualTo("LOCKED");

        start(player, second.get("id").asLong())
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("LESSON_LOCKED"));

        JsonNode run = call(start(player, first.get("id").asLong())
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/me/runs/")))
                .andExpect(jsonPath("$.mode").value("LESSON"))
                .andExpect(jsonPath("$.current.options").exists())
                .andExpect(jsonPath("$.current.explanation").doesNotExist()));
        long runId = run.get("id").asLong();
        start(player, first.get("id").asLong())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(runId));

        String stranger = TestApi.registerPlayer(mvc, TestApi.uniqueName("strn"));
        mvc.perform(get("/api/me/runs/" + runId).header(HttpHeaders.AUTHORIZATION, bearer(stranger)))
                .andExpect(status().isNotFound());

        JsonNode view = run.get("current");
        answer(player, runId, view, Map.of("text", "wrong shape"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("ANSWER_SHAPE_MISMATCH"));
        String notCurrent = JSON.writeValueAsString(Map.of("challengeId", view.get("challengeId").asLong() + 1,
                "contentVersion", 0, "answer", Map.of("optionId", 0)));
        mvc.perform(post("/api/me/runs/" + runId + "/answers").header(HttpHeaders.AUTHORIZATION, bearer(player))
                        .contentType(MediaType.APPLICATION_JSON).content(notCurrent))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("NOT_CURRENT_CHALLENGE"));

        long expectedXp = 0;
        int[] reputation = new int[3];
        JsonNode last = null;
        int total = run.get("total").asInt();
        for (int i = 0; i < total; i++) {
            JsonNode admin1 = adminView(admin, view.get("challengeId").asLong());
            boolean scenario = "WORKPLACE_SCENARIO".equals(view.get("type").asString());
            expectedXp += scenario ? 10 : 10L * admin1.get("difficulty").asInt() * 3 / 2;
            last = call(answer(player, runId, view, AnswerKeys.correctAnswer(admin1, view)).andExpect(status().isOk()));
            if (!scenario) {
                assertThat(last.get("correct").asBoolean()).as(view.get("type").asString()).isTrue();
                assertThat(last.get("xp").get("firstTryBonus").asBoolean()).isTrue();
            } else {
                reputation[0] += last.get("reputation").get("security").asInt();
                reputation[1] += last.get("reputation").get("operations").asInt();
                reputation[2] += last.get("reputation").get("management").asInt();
            }
            JsonNode next = call(mvc.perform(get("/api/me/runs/" + runId)
                    .header(HttpHeaders.AUTHORIZATION, bearer(player))).andExpect(status().isOk()));
            view = next.get("current");
        }
        assertThat(view == null || view.isNull()).isTrue();
        answer(player, runId, run.get("current"), Map.of("optionId", 0))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("ALREADY_ANSWERED"));

        assertThat(last.get("run").get("status").asString()).isEqualTo("COMPLETED");
        assertThat(last.get("run").get("passed").asBoolean()).isTrue();
        assertThat(last.get("run").get("scorePercent").asInt()).isEqualTo(100);
        assertThat(last.get("run").get("unlockedLessonIds").get(0).asLong()).isEqualTo(second.get("id").asLong());
        assertThat(last.get("storyPoints").get("sources").toString()).contains("LESSON_PASSED");

        int level = LevelCurve.levelFor(expectedXp);
        long levelStoryPoints = 0;
        for (int reached = 2; reached <= level; reached++) {
            levelStoryPoints += 10L * reached;
        }
        JsonNode me = call(mvc.perform(get("/api/me").header(HttpHeaders.AUTHORIZATION, bearer(player)))
                .andExpect(status().isOk()));
        JsonNode profile = me.get("player");
        assertThat(profile.get("totalXp").asLong()).isEqualTo(expectedXp);
        assertThat(profile.get("level").asInt()).isEqualTo(level);
        assertThat(profile.get("alchemyUnlocked").asBoolean()).isTrue();
        assertThat(profile.get("wallet").get("storyPoints").asLong()).isEqualTo(100 + 40 + 5 + levelStoryPoints);
        assertThat(profile.get("wallet").get("coffeeBeans").asInt()).isIn(3, 5);

        JsonNode after = roadmap(player).get("chapters").get(0).get("lessons");
        assertThat(after.get(0).get("state").asString()).isEqualTo("COMPLETED");
        assertThat(after.get(1).get("state").asString()).isEqualTo("AVAILABLE");

        JsonNode replay = call(start(player, first.get("id").asLong())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mode").value("REPLAY")));

        // Replaying a scenario pays XP but leaves reputation where the first answer put it (design §10.6, Q3).
        long replayId = replay.get("id").asLong();
        view = replay.get("current");
        int replayTotal = replay.get("total").asInt();
        for (int i = 0; i < replayTotal; i++) {
            JsonNode keys = adminView(admin, view.get("challengeId").asLong());
            JsonNode result = call(answer(player, replayId, view, AnswerKeys.correctAnswer(keys, view))
                    .andExpect(status().isOk()));
            if ("WORKPLACE_SCENARIO".equals(view.get("type").asString())) {
                JsonNode change = result.path("reputation");
                assertThat(change.isNull() || change.isMissingNode()).as("reputation on a replay").isTrue();
                assertThat(result.get("xp").get("awarded").asInt()).isPositive();
            }
            view = call(mvc.perform(get("/api/me/runs/" + replayId)
                    .header(HttpHeaders.AUTHORIZATION, bearer(player))).andExpect(status().isOk())).get("current");
        }
        long playerId = users.findByUsernameKey(User.usernameKey(playerName)).orElseThrow().getId();
        PlayerProfile stored = profiles.findById(playerId).orElseThrow();
        assertThat(stored.getReputation().getSecurity()).isEqualTo(reputation[0]);
        assertThat(stored.getReputation().getOperations()).isEqualTo(reputation[1]);
        assertThat(stored.getReputation().getManagement()).isEqualTo(reputation[2]);
    }

    @Test
    void aWrongFirstAnswerEarnsNoXpAndShowsTheRightOne() throws Exception {
        String admin = TestApi.adminToken(mvc, users, passwordEncoder);
        String player = TestApi.registerPlayer(mvc, TestApi.uniqueName("wrng"));
        long lessonId = roadmap(player).get("chapters").get(0).get("lessons").get(0).get("id").asLong();
        JsonNode run = call(start(player, lessonId).andExpect(status().isCreated()));
        JsonNode view = run.get("current");
        assertThat(view.get("type").asString()).isEqualTo("MULTIPLE_CHOICE");
        JsonNode keys = adminView(admin, view.get("challengeId").asLong());
        Map<String, Object> right = AnswerKeys.correctAnswer(keys, view);
        answer(player, run.get("id").asLong(), view, AnswerKeys.wrongOption(keys, view))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(false))
                .andExpect(jsonPath("$.xp.awarded").value(0))
                .andExpect(jsonPath("$.correctAnswer.optionId").value(right.get("optionId")))
                .andExpect(jsonPath("$.explanation").isNotEmpty());
    }
}
