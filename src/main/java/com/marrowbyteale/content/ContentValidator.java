package com.marrowbyteale.content;

import com.marrowbyteale.common.error.FieldProblem;
import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.dto.ChallengeRequest;
import com.marrowbyteale.content.dto.ChapterRequest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Component;

/**
 * Content rules that a field annotation cannot express (design §7.3), run on every admin save and on seeding.
 * A failure is {@code 400 VALIDATION_FAILED} naming the field. Structural lesson and chapter rules on publish are
 * Future Work in the presentation slice.
 */
@Component
public class ContentValidator {

    public void validateChapter(ChapterRequest request) {
        if (!CampusBuildings.KEYS.contains(request.buildingKey())) {
            fail(List.of(new FieldProblem("buildingKey", "One of " + String.join(", ",
                    CampusBuildings.KEYS.stream().sorted().toList()) + ".")));
        }
    }

    public void validateChallenge(ChallengeRequest request) {
        List<FieldProblem> problems = new ArrayList<>();
        switch (request) {
            case ChallengeRequest.MultipleChoice mc -> exactlyOneCorrect(mc.options(), "options", problems);
            case ChallengeRequest.PredictOutput po -> { }
            case ChallengeRequest.SpotTheBug sb -> {
                int lineCount = lineCount(sb.code());
                if (sb.buggyLine() > lineCount) {
                    problems.add(new FieldProblem("buggyLine", "The code has only " + lineCount + " lines."));
                }
                exactlyOneCorrect(sb.fixOptions(), "fixOptions", problems);
            }
            case ChallengeRequest.FillInTheBlank fb -> {
                if (countOccurrences(fb.codeTemplate(), FillInTheBlankChallenge.BLANK) != 1) {
                    problems.add(new FieldProblem("codeTemplate", "Must contain exactly one {{blank}}."));
                }
            }
            case ChallengeRequest.OrderLines ol -> validateOrders(ol, problems);
            case ChallengeRequest.WorkplaceScenario ws -> {
                if (ws.difficulty() != 1) {
                    problems.add(new FieldProblem("difficulty", "A workplace scenario has difficulty 1."));
                }
                long best = ws.options().stream().filter(o -> o.tier() == ScenarioTier.BEST).count();
                if (best != 1) {
                    problems.add(new FieldProblem("options", "Exactly one option must be BEST."));
                }
            }
        }
        if (!problems.isEmpty()) {
            fail(problems);
        }
    }

    /** Lines of a code block; a final line break does not start another line. */
    static int lineCount(String code) {
        String trimmed = code.endsWith("\n") ? code.substring(0, code.length() - 1) : code;
        return trimmed.split("\n", -1).length;
    }

    private static void exactlyOneCorrect(List<ChallengeRequest.Option> options, String field,
            List<FieldProblem> problems) {
        if (options.stream().filter(o -> Boolean.TRUE.equals(o.correct())).count() != 1) {
            problems.add(new FieldProblem(field, "Exactly one option must be correct."));
        }
    }

    private static void validateOrders(ChallengeRequest.OrderLines request, List<FieldProblem> problems) {
        int n = request.lines().size();
        Set<List<String>> seen = new HashSet<>();
        seen.add(request.lines());
        for (int i = 0; i < request.acceptedOrders().size(); i++) {
            String field = "acceptedOrders[" + i + "]";
            int[] order = parseOrder(request.acceptedOrders().get(i));
            if (order == null || !isPermutation(order, n)) {
                problems.add(new FieldProblem(field, "Must list each index 0-" + (n - 1) + " exactly once."));
                continue;
            }
            List<String> texts = Arrays.stream(order).mapToObj(request.lines()::get).toList();
            if (!seen.add(texts)) {
                problems.add(new FieldProblem(field, "Gives the same text order as the lines or another order."));
            }
        }
    }

    private static int[] parseOrder(String order) {
        try {
            return Arrays.stream(order.split(",")).mapToInt(Integer::parseInt).toArray();
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static boolean isPermutation(int[] order, int n) {
        if (order.length != n) {
            return false;
        }
        boolean[] used = new boolean[n];
        for (int index : order) {
            if (index < 0 || index >= n || used[index]) {
                return false;
            }
            used[index] = true;
        }
        return true;
    }

    private static int countOccurrences(String text, String needle) {
        int count = 0;
        for (int at = text.indexOf(needle); at >= 0; at = text.indexOf(needle, at + needle.length())) {
            count++;
        }
        return count;
    }

    private static void fail(List<FieldProblem> problems) {
        String detail = problems.size() == 1 ? "1 field is invalid." : problems.size() + " fields are invalid.";
        throw new MarrowbyTealeException(ProblemCode.VALIDATION_FAILED, detail, problems);
    }
}
