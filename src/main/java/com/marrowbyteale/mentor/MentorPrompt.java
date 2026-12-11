package com.marrowbyteale.mentor;

import com.marrowbyteale.content.Lesson;
import com.marrowbyteale.content.dto.ChallengeView;
import com.marrowbyteale.content.dto.ChallengeView.LineView;
import com.marrowbyteale.content.dto.ChallengeView.OptionView;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/**
 * The mentor's system prompt (design §17.2 "What the mentor sees"): Ruth's persona from {@code docs/story.md}, the
 * lesson's concept and the current challenge as the player sees it. The challenge comes only as a
 * {@link ChallengeView}, which by construction holds no answer data (§9.3, D149), and is rendered as plain text with
 * the labels the run page shows ({@code A.}, {@code B.}, …) and numbered code lines, never with an
 * {@code optionId} or {@code lineKey}. The hint is left out: it is a separate clue. No username is sent (§18.1).
 */
@Component
public class MentorPrompt {

    static final String PERSONA_RESOURCE = "prompts/mentor-system.txt";
    static final int MAX_CONCEPT_CHARACTERS = 4_000;
    private static final String LETTERS = "ABCDEFGHIJ";
    private static final String BLANK = "{{blank}}";

    private final String persona;

    public MentorPrompt() {
        this.persona = loadPersona();
    }

    static String loadPersona() {
        try {
            return new ClassPathResource(PERSONA_RESOURCE).getContentAsString(StandardCharsets.UTF_8).strip();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + PERSONA_RESOURCE, e);
        }
    }

    /** The whole system text for one message; {@code current} is {@code null} for a question about the lesson. */
    public String system(Lesson lesson, ChallengeView current) {
        StringBuilder text = new StringBuilder(persona).append("\n\n");
        text.append("--- The lesson your colleague is on ---\n");
        text.append("Title: ").append(lesson.getTitle()).append('\n');
        String concept = lesson.getConceptMarkdown() == null ? "" : lesson.getConceptMarkdown().strip();
        if (concept.length() > MAX_CONCEPT_CHARACTERS) {
            concept = concept.substring(0, MAX_CONCEPT_CHARACTERS) + " …";
        }
        text.append("Concept:\n").append(concept).append("\n\n");
        if (current == null) {
            text.append("No challenge is open: your colleague is asking about the lesson's concept.\n");
        } else {
            text.append("--- The challenge your colleague is working on, exactly as they see it ---\n");
            text.append(challenge(current));
        }
        return text.toString();
    }

    /** A challenge view as plain text, in the order and with the labels the run page shows. */
    static String challenge(ChallengeView view) {
        StringBuilder text = new StringBuilder();
        text.append("Type: ").append(view.type().name().toLowerCase(Locale.ROOT).replace('_', ' ')).append('\n');
        text.append("Difficulty: ").append(view.difficulty()).append(" of 3\n");
        text.append("Question:\n").append(view.prompt().strip()).append("\n");
        switch (view.type()) {
            case MULTIPLE_CHOICE -> {
                code(text, "Code", view.code());
                options(text, "Options", view.options());
            }
            case PREDICT_OUTPUT -> {
                code(text, "Code (your colleague types what it prints)", view.code());
            }
            case FILL_IN_THE_BLANK -> {
                code(text, "Code with one blank, shown as ____ (your colleague types the missing part)",
                        view.codeTemplate().replace(BLANK, "____"));
            }
            case SPOT_THE_BUG -> {
                code(text, "Code (one line has the bug; your colleague picks the line and a fix)", view.code());
                options(text, "Possible fixes", view.fixOptions());
            }
            case ORDER_LINES -> {
                text.append("Lines to put in order, as currently shuffled:\n");
                for (LineView line : view.lines()) {
                    text.append("- ").append(line.text()).append('\n');
                }
            }
            case WORKPLACE_SCENARIO -> {
                text.append("This is a workplace decision: every choice is allowed, some serve the team better.\n");
                options(text, "Choices", view.options());
            }
        }
        return text.toString();
    }

    private static void code(StringBuilder text, String heading, String code) {
        if (code == null || code.isBlank()) {
            return;
        }
        text.append(heading).append(":\n");
        List<String> lines = code.lines().toList();
        for (int i = 0; i < lines.size(); i++) {
            text.append(String.format(Locale.ROOT, "%2d | %s", i + 1, lines.get(i))).append('\n');
        }
    }

    private static void options(StringBuilder text, String heading, List<OptionView> options) {
        text.append(heading).append(":\n");
        for (int i = 0; i < options.size(); i++) {
            text.append(LETTERS.charAt(i)).append(". ").append(options.get(i).text()).append('\n');
        }
    }
}
