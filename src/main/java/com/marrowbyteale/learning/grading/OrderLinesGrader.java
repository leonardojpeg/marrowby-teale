package com.marrowbyteale.learning.grading;

import com.marrowbyteale.content.CodeLine;
import com.marrowbyteale.content.OrderLinesChallenge;
import com.marrowbyteale.learning.grading.Answer.LineOrderAnswer;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

/**
 * The keys must be exactly the challenge's keys, each once. They are then mapped to their texts, and the answer is
 * correct when that text sequence equals the canonical order's or an accepted alternative's (Requirement 6.5).
 * Comparing text makes identical lines, such as two closing-brace lines, interchangeable.
 */
@Component
public class OrderLinesGrader implements AnswerGrader<OrderLinesChallenge> {

    @Override
    public Class<OrderLinesChallenge> challengeClass() {
        return OrderLinesChallenge.class;
    }

    @Override
    public boolean isCorrect(OrderLinesChallenge challenge, Answer answer) {
        List<String> keys = AnswerGrader.expect(answer, LineOrderAnswer.class).lineKeys();
        List<CodeLine> lines = challenge.getLines();
        Map<String, String> textByKey = lines.stream()
                .collect(Collectors.toMap(CodeLine::getLineKey, CodeLine::getText));
        if (keys == null || keys.size() != lines.size() || !new HashSet<>(keys).equals(textByKey.keySet())) {
            throw AnswerGrader.mismatch("Send every line key of the challenge exactly once.");
        }
        List<String> submitted = keys.stream().map(textByKey::get).toList();
        List<String> canonical = lines.stream().map(CodeLine::getText).toList();
        if (submitted.equals(canonical)) {
            return true;
        }
        return challenge.getAcceptedOrders().stream()
                .map(order -> Arrays.stream(order.split(",")).map(Integer::valueOf).map(canonical::get).toList())
                .anyMatch(submitted::equals);
    }
}
