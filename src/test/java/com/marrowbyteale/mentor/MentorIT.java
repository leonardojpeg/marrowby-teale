package com.marrowbyteale.mentor;

import static com.marrowbyteale.support.TestApi.bearer;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.marrowbyteale.account.UserRepository;
import com.marrowbyteale.support.AnswerKeys;
import com.marrowbyteale.support.TestApi;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.model.Generation;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * The mentor with a stub {@link ChatModel} in place of OpenAI (design §17.2, §24): the prompt holds the challenge as
 * the player sees it and none of its answer data, the conversation remembers earlier messages, asking gives up the
 * first-try bonus, a model failure answers 503 and gives it back, and refused requests never reach the model.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(MentorIT.StubModelConfig.class)
class MentorIT {

    static final String REPLY = "Look at line 2 again. What does Gerald think it prints first?";
    static final StubChatModel MODEL = new StubChatModel();
    private static final JsonMapper JSON = JsonMapper.builder().build();

    @TestConfiguration
    static class StubModelConfig {
        @Bean
        ChatModel stubChatModel() {
            return MODEL;
        }
    }

    /** Records every prompt; answers {@link #REPLY}, or throws while {@code failing}, like a model that is down. */
    static final class StubChatModel implements ChatModel {
        final List<Prompt> prompts = new CopyOnWriteArrayList<>();
        volatile boolean failing;

        @Override
        public ChatResponse call(Prompt prompt) {
            prompts.add(prompt);
            if (failing) {
                throw new IllegalStateException("connection refused");
            }
            return new ChatResponse(List.of(new Generation(new AssistantMessage(REPLY))));
        }
    }

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder passwordEncoder;

    private JsonNode call(ResultActions actions) throws Exception {
        return JSON.readTree(actions.andReturn().getResponse().getContentAsString());
    }

    private JsonNode firstChapterLessons(String token) throws Exception {
        return call(mvc.perform(get("/api/me/roadmap").header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk())).get("chapters").get(0).get("lessons");
    }

    private JsonNode startRun(String token, long lessonId) throws Exception {
        return call(mvc.perform(post("/api/me/runs").header(HttpHeaders.AUTHORIZATION, bearer(token))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"lessonId\":" + lessonId + "}"))
                .andExpect(status().isCreated()));
    }

    private JsonNode run(String token, long runId) throws Exception {
        return call(mvc.perform(get("/api/me/runs/" + runId).header(HttpHeaders.AUTHORIZATION, bearer(token)))
                .andExpect(status().isOk()));
    }

    private JsonNode adminView(String admin, long challengeId) throws Exception {
        return call(mvc.perform(get("/api/admin/challenges/" + challengeId)
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))).andExpect(status().isOk()));
    }

    static ResultActions mentor(MockMvc mvc, String token, long lessonId, Long challengeId, String text)
            throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        if (challengeId != null) {
            body.put("challengeId", challengeId);
        }
        body.put("text", text);
        return mvc.perform(post("/api/me/mentor/conversations/" + lessonId + "/messages")
                .header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(JSON.writeValueAsString(body)));
    }

    static ResultActions answer(MockMvc mvc, String token, long runId, JsonNode view, Map<String, Object> answer)
            throws Exception {
        String body = JSON.writeValueAsString(Map.of("challengeId", view.get("challengeId").asLong(),
                "contentVersion", view.get("contentVersion").asInt(), "answer", answer));
        return mvc.perform(post("/api/me/runs/" + runId + "/answers").header(HttpHeaders.AUTHORIZATION, bearer(token))
                .contentType(MediaType.APPLICATION_JSON).content(body));
    }

    @Test
    void ruthSeesOnlyWhatThePlayerSeesAndAskingCostsTheBonus() throws Exception {
        String admin = TestApi.adminToken(mvc, users, passwordEncoder);
        String playerName = TestApi.uniqueName("mnt");
        String player = TestApi.registerPlayer(mvc, playerName);
        long lessonId = firstChapterLessons(player).get(0).get("id").asLong();
        JsonNode started = startRun(player, lessonId);
        long runId = started.get("id").asLong();
        JsonNode view = started.get("current");
        long challengeId = view.get("challengeId").asLong();
        JsonNode key = adminView(admin, challengeId);

        mentor(mvc, player, lessonId, challengeId, "Where should I start?")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value(REPLY));
        Prompt first = MODEL.prompts.getLast();
        String system = first.getSystemMessage().getText();
        assertThat(system).contains(view.get("prompt").asString().strip(), "Ruth Adeyemi")
                .doesNotContain(key.get("explanation").asString().strip())
                .doesNotContain(playerName);
        if (key.hasNonNull("hint") && !key.get("hint").asString().isBlank()) {
            assertThat(system).doesNotContain(key.get("hint").asString().strip());
        }
        for (JsonNode option : view.path("options")) {
            assertThat(system).contains(". " + option.get("text").asString());
        }
        assertThat(first.getInstructions()).hasSize(2);
        assertThat(first.getInstructions().getLast().getText()).isEqualTo("Where should I start?");

        // A question about the lesson continues the same conversation, so the earlier exchange is in the history.
        mentor(mvc, player, lessonId, null, "What is a String again?").andExpect(status().isOk());
        List<Message> second = MODEL.prompts.getLast().getInstructions();
        assertThat(second).hasSize(4);
        assertThat(second.get(1).getText()).isEqualTo("Where should I start?");
        assertThat(second.get(2).getText()).isEqualTo(REPLY);
        assertThat(second.getFirst().getText()).contains("No challenge is open");

        JsonNode xp = call(answer(mvc, player, runId, view, AnswerKeys.correctAnswer(key, view))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.correct").value(true))
                .andExpect(jsonPath("$.xp.firstTryBonus").value(false))).get("xp");
        assertThat(xp.get("awarded").asInt()).as("no ×1.5 after asking Ruth").isEqualTo(xp.get("base").asInt());

        int calls = MODEL.prompts.size();
        mentor(mvc, player, lessonId, challengeId, "And now?").andExpect(status().isNotFound());
        assertThat(MODEL.prompts).hasSize(calls);

        JsonNode next = run(player, runId).get("current");
        long nextId = next.get("challengeId").asLong();
        MODEL.failing = true;
        try {
            mentor(mvc, player, lessonId, nextId, "Help?")
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.code").value("AI_UNAVAILABLE"))
                    .andExpect(jsonPath("$.detail").value(MentorService.UNAVAILABLE_LINE))
                    .andExpect(jsonPath("$.note").value(MentorService.UNAVAILABLE_NOTE));
        } finally {
            MODEL.failing = false;
        }
        // The failed call helped nobody, so the bonus is back (a scenario never has one).
        boolean gradable = !"WORKPLACE_SCENARIO".equals(next.get("type").asString());
        answer(mvc, player, runId, next, AnswerKeys.correctAnswer(adminView(admin, nextId), next))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.xp.firstTryBonus").value(gradable));
    }

    @Test
    void refusedQuestionsNeverReachTheModel() throws Exception {
        String admin = TestApi.adminToken(mvc, users, passwordEncoder);
        String player = TestApi.registerPlayer(mvc, TestApi.uniqueName("mnr"));
        JsonNode lessons = firstChapterLessons(player);
        long firstLesson = lessons.get(0).get("id").asLong();
        long secondLesson = lessons.get(1).get("id").asLong();
        long otherLessonChallenge = call(mvc.perform(get("/api/admin/challenges?lessonId=" + secondLesson)
                .header(HttpHeaders.AUTHORIZATION, bearer(admin))).andExpect(status().isOk())).get(0).get("id")
                .asLong();
        JsonNode view = startRun(player, firstLesson).get("current");
        int calls = MODEL.prompts.size();

        mentor(mvc, player, secondLesson, null, "Hello?")
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("LESSON_LOCKED"));
        mentor(mvc, player, 999_999_999L, null, "Hello?").andExpect(status().isNotFound());
        mentor(mvc, player, firstLesson, null, " ")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors[0].field").value("text"));
        mentor(mvc, player, firstLesson, null, "x".repeat(501)).andExpect(status().isBadRequest());
        mentor(mvc, player, firstLesson, otherLessonChallenge, "Hello?")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("challengeId"));
        // Another player has no open run of the lesson, so the same challenge is not theirs to ask about.
        String stranger = TestApi.registerPlayer(mvc, TestApi.uniqueName("mns"));
        mentor(mvc, stranger, firstLesson, view.get("challengeId").asLong(), "Hello?")
                .andExpect(status().isNotFound());

        assertThat(MODEL.prompts).hasSize(calls);
    }
}
