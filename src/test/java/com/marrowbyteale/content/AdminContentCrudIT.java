package com.marrowbyteale.content;

import static com.marrowbyteale.support.TestApi.bearer;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.marrowbyteale.account.UserRepository;
import com.marrowbyteale.support.TestApi;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import org.junit.jupiter.api.BeforeEach;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

/** Admin CRUD for chapters, lessons and every challenge type, with validation and conflict answers. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AdminContentCrudIT {

    private static final String META = "A lesson about the very first steps in Java, written for the admin CRUD test.";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UserRepository users;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private String admin;

    @BeforeEach
    void logIn() throws Exception {
        admin = TestApi.adminToken(mvc, users, passwordEncoder);
    }

    private ResultActions send(MockHttpServletRequestBuilder request, String json) throws Exception {
        return mvc.perform(request.header(HttpHeaders.AUTHORIZATION, bearer(admin))
                .contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions read(String path) throws Exception {
        return mvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, bearer(admin)));
    }

    private static String chapterJson(String slug, int position, String title) {
        return """
                {"title":"%s","slug":"%s","summary":"Where it starts.","buildingKey":"annex","position":%d,
                 "status":"DRAFT"}""".formatted(title, slug, position);
    }

    private static int freePosition() {
        return ThreadLocalRandom.current().nextInt(1_000, 1_000_000_000);
    }

    private static String slug(String prefix) {
        return prefix + "-" + TestApi.uniqueName("x").substring(2);
    }

    private long createChapter() throws Exception {
        String body = send(post("/api/admin/chapters"), chapterJson(slug("ch"), freePosition(), "Test chapter"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    private long createLesson(long chapterId) throws Exception {
        String json = """
                {"chapterId":%d,"title":"Hello","slug":"%s","conceptMarkdown":"Java starts in main.",
                 "metaDescription":"%s","position":1,"kind":"REGULAR","status":"DRAFT"}"""
                .formatted(chapterId, slug("ls"), META);
        String body = send(post("/api/admin/lessons"), json)
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/admin/lessons/")))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.id")).longValue();
    }

    @Test
    void chapterCreateReadUpdateDelete() throws Exception {
        String slug = slug("crud");
        String body = send(post("/api/admin/chapters"), chapterJson(slug, freePosition(), "First"))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/admin/chapters/")))
                .andExpect(jsonPath("$.slug").value(slug))
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(body, "$.id")).longValue();

        read("/api/admin/chapters/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.title").value("First"));
        send(put("/api/admin/chapters/" + id), chapterJson(slug, freePosition(), "Renamed"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Renamed"));
        read("/api/admin/chapters").andExpect(status().isOk()).andExpect(jsonPath("$[?(@.id == %d)]", id).exists());
        mvc.perform(delete("/api/admin/chapters/" + id).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        read("/api/admin/chapters/" + id).andExpect(status().isNotFound()).andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    void duplicateSlugIs409() throws Exception {
        String slug = slug("dup");
        send(post("/api/admin/chapters"), chapterJson(slug, freePosition(), "One")).andExpect(status().isCreated());
        send(post("/api/admin/chapters"), chapterJson(slug, freePosition(), "Two"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("SLUG_TAKEN"))
                .andExpect(jsonPath("$.errors[0].field").value("slug"));
    }

    @Test
    void invalidBodiesAre400WithFieldErrors() throws Exception {
        send(post("/api/admin/chapters"), chapterJson("Bad Slug", 0, ""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(3));
        send(post("/api/admin/chapters"), chapterJson(slug("unk"), freePosition(), "T").replace("{", "{\"color\":\"red\","))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("color"));
        send(post("/api/admin/chapters"), chapterJson(slug("bld"), freePosition(), "T").replace("annex", "moon"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("buildingKey"));
        read("/api/admin/chapters/-4").andExpect(status().isBadRequest());
        read("/api/admin/chapters/abc").andExpect(status().isBadRequest());
    }

    @Test
    void everyChallengeTypeRoundTrips() throws Exception {
        long lessonId = createLesson(createChapter());
        Map<String, String> bodies = Map.of(
                "MULTIPLE_CHOICE", """
                        "code":"int x = 1;","options":[{"text":"1","correct":true},{"text":"2","correct":false}]""",
                "PREDICT_OUTPUT", """
                        "code":"System.out.println(2);","expectedOutput":"2\"""",
                "SPOT_THE_BUG", """
                        "code":"int a = 1\\nint b = 2;","buggyLine":1,
                        "fixOptions":[{"text":"Add ;","correct":true},{"text":"Remove int","correct":false}]""",
                "FILL_IN_THE_BLANK", """
                        "codeTemplate":"{{blank}} x = 1;","acceptedAnswers":["int","var"]""",
                "ORDER_LINES", """
                        "lines":["a();","b();","c();"],"acceptedOrders":["1,0,2"]""",
                "WORKPLACE_SCENARIO", """
                        "options":[{"text":"Ask Ruth","tier":"BEST","securityDelta":0,"operationsDelta":1,"managementDelta":0},
                                   {"text":"Ignore it","tier":"POOR","securityDelta":-1,"operationsDelta":0,"managementDelta":0}]""");
        int position = 1;
        for (Map.Entry<String, String> entry : bodies.entrySet()) {
            String json = """
                    {"type":"%s","lessonId":%d,"position":%d,"difficulty":1,"topic":"BASICS","prompt":"Try it.",
                     "explanation":"Because.",%s}""".formatted(entry.getKey(), lessonId, position++, entry.getValue());
            String body = send(post("/api/admin/challenges"), json)
                    .andExpect(status().isCreated())
                    .andExpect(header().string(HttpHeaders.LOCATION, startsWith("/api/admin/challenges/")))
                    .andExpect(jsonPath("$.type").value(entry.getKey()))
                    .andExpect(jsonPath("$.contentVersion").value(0))
                    .andReturn().getResponse().getContentAsString();
            long id = ((Number) JsonPath.read(body, "$.id")).longValue();
            read("/api/admin/challenges/" + id).andExpect(status().isOk()).andExpect(jsonPath("$.type").value(entry.getKey()));
        }
        read("/api/admin/challenges?lessonId=" + lessonId).andExpect(jsonPath("$.length()").value(6));
        read("/api/admin/challenges?lessonId=" + lessonId + "&type=ORDER_LINES")
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].lines.length()").value(3))
                .andExpect(jsonPath("$[0].lines[0].key").isNotEmpty())
                .andExpect(jsonPath("$[0].acceptedOrders[0]").value("1,0,2"));
        read("/api/admin/challenges?lessonId=" + lessonId + "&type=SPOT_THE_BUG")
                .andExpect(jsonPath("$[0].buggyLine").value(1))
                .andExpect(jsonPath("$[0].fixOptions[0].correct").value(true))
                .andExpect(jsonPath("$[0].options").doesNotExist());
    }

    @Test
    void updateRaisesTheContentVersionUnlessOnlyTheHintChanges() throws Exception {
        long lessonId = createLesson(createChapter());
        String template = """
                {"type":"PREDICT_OUTPUT","lessonId":%d,"position":1,"difficulty":1,"topic":"BASICS","prompt":"%s",
                 "explanation":"Because.","hint":"%s","code":"System.out.println(2);","expectedOutput":"2"}""";
        String body = send(post("/api/admin/challenges"), template.formatted(lessonId, "What prints?", "Look"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        long id = ((Number) JsonPath.read(body, "$.id")).longValue();

        send(put("/api/admin/challenges/" + id), template.formatted(lessonId, "What prints?", "Look closer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contentVersion").value(0))
                .andExpect(jsonPath("$.hint").value("Look closer"));
        send(put("/api/admin/challenges/" + id), template.formatted(lessonId, "What is printed?", "Look closer"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.contentVersion").value(1));

        String asMultipleChoice = """
                {"type":"MULTIPLE_CHOICE","lessonId":%d,"position":1,"difficulty":1,"topic":"BASICS","prompt":"p",
                 "explanation":"e","options":[{"text":"1","correct":true},{"text":"2","correct":false}]}"""
                .formatted(lessonId);
        send(put("/api/admin/challenges/" + id), asMultipleChoice)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("TYPE_CHANGE_NOT_ALLOWED"));
        send(post("/api/admin/challenges"), asMultipleChoice)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("POSITION_TAKEN"));

        mvc.perform(delete("/api/admin/challenges/" + id).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        read("/api/admin/challenges/" + id).andExpect(status().isNotFound());
    }

    @Test
    void contentRulesAre400() throws Exception {
        long lessonId = createLesson(createChapter());
        String scenario = """
                {"type":"WORKPLACE_SCENARIO","lessonId":%d,"position":1,"difficulty":2,"topic":"OTHER","prompt":"p",
                 "explanation":"e","options":[{"text":"a","tier":"GOOD","securityDelta":0,"operationsDelta":0,"managementDelta":0},
                 {"text":"b","tier":"POOR","securityDelta":0,"operationsDelta":0,"managementDelta":0}]}""".formatted(lessonId);
        send(post("/api/admin/challenges"), scenario)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.errors.length()").value(2));
        send(post("/api/admin/challenges"), "{\"type\":\"ESSAY\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("type"));
        send(post("/api/admin/challenges"), scenario.replace("\"lessonId\":" + lessonId, "\"lessonId\":999999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deletingAChapterRemovesItsLessonsAndChallenges() throws Exception {
        long chapterId = createChapter();
        long lessonId = createLesson(chapterId);
        send(post("/api/admin/challenges"), """
                {"type":"FILL_IN_THE_BLANK","lessonId":%d,"position":1,"difficulty":1,"topic":"BASICS","prompt":"p",
                 "explanation":"e","codeTemplate":"{{blank}} x;","acceptedAnswers":["int"]}""".formatted(lessonId))
                .andExpect(status().isCreated());

        mvc.perform(delete("/api/admin/chapters/" + chapterId).header(HttpHeaders.AUTHORIZATION, bearer(admin)))
                .andExpect(status().isNoContent());
        read("/api/admin/lessons/" + lessonId).andExpect(status().isNotFound());
        read("/api/admin/challenges?lessonId=" + lessonId).andExpect(jsonPath("$.length()").value(0));
    }
}
