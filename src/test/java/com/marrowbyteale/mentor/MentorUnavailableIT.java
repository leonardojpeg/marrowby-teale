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
import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * With the provider {@code none} (the default, and the only setting in CI) no chat model exists, and the mentor
 * answers with Ruth's in-character line and the plain note (D196, Requirement 16.6) while everything else works:
 * the player keeps the first-try bonus, because nobody helped them.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class MentorUnavailableIT {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    @Autowired
    private MockMvc mvc;
    @Autowired
    private UserRepository users;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private ObjectProvider<ChatModel> chatModels;

    @Test
    void withoutAModelRuthIsInAMeeting() throws Exception {
        assertThat(chatModels.getIfAvailable()).as("provider none creates no chat model").isNull();
        String admin = TestApi.adminToken(mvc, users, passwordEncoder);
        String player = TestApi.registerPlayer(mvc, TestApi.uniqueName("mnu"));
        JsonNode lessons = JSON.readTree(mvc.perform(get("/api/me/roadmap")
                        .header(HttpHeaders.AUTHORIZATION, bearer(player)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString())
                .get("chapters").get(0).get("lessons");
        long lessonId = lessons.get(0).get("id").asLong();
        JsonNode run = JSON.readTree(mvc.perform(post("/api/me/runs").header(HttpHeaders.AUTHORIZATION, bearer(player))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"lessonId\":" + lessonId + "}"))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString());
        JsonNode view = run.get("current");
        long challengeId = view.get("challengeId").asLong();

        MentorIT.mentor(mvc, player, lessonId, challengeId, "Where should I start?")
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AI_UNAVAILABLE"))
                .andExpect(jsonPath("$.title").value("AI tutor unavailable"))
                .andExpect(jsonPath("$.detail").value(
                        "Ruth is in a meeting. Gerald is available, if you want to talk it through with him."))
                .andExpect(jsonPath("$.note").value("AI tutor unavailable"));
        MentorIT.mentor(mvc, player, lessonId, null, "What is a String?")
                .andExpect(status().isServiceUnavailable());
        // Access is still checked first: a locked lesson is a 403, not a 503.
        MentorIT.mentor(mvc, player, lessons.get(1).get("id").asLong(), null, "Hello?")
                .andExpect(status().isForbidden());

        JsonNode key = JSON.readTree(mvc.perform(get("/api/admin/challenges/" + challengeId)
                        .header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString());
        MentorIT.answer(mvc, player, run.get("id").asLong(), view, AnswerKeys.correctAnswer(key, view))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.xp.firstTryBonus").value(true));
    }
}
