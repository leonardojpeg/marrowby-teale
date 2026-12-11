package com.marrowbyteale.learning.grading;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.marrowbyteale.common.error.MarrowbyTealeException;
import com.marrowbyteale.common.error.ProblemCode;
import com.marrowbyteale.content.CodeLine;
import com.marrowbyteale.content.OrderLinesChallenge;
import com.marrowbyteale.learning.grading.Answer.LineOrderAnswer;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OrderLinesGraderTest {

    private final OrderLinesGrader grader = new OrderLinesGrader();
    /** Canonical a, b, c, d; the alternative 1,0,2,3 swaps the two independent first lines. */
    private final OrderLinesChallenge challenge = GradingFixtures.build(GradingFixtures.orderLines(
            List.of("int a = 1;", "int b = 2;", "int c = a + b;", "print(c);"), List.of("1,0,2,3")),
            OrderLinesChallenge.class);

    private List<String> keysInOrder(int... indexes) {
        List<CodeLine> lines = challenge.getLines();
        return IntStream.of(indexes).mapToObj(i -> lines.get(i).getLineKey()).toList();
    }

    @ParameterizedTest(name = "{0} -> {1}")
    @CsvSource({"'0,1,2,3', true", "'1,0,2,3', true", "'0,2,1,3', false", "'3,2,1,0', false", "'0,1,3,2', false"})
    void theCanonicalOrderAndEveryAcceptedOrderAreRight(String order, boolean correct) {
        int[] indexes = List.of(order.split(",")).stream().mapToInt(Integer::parseInt).toArray();
        assertThat(grader.isCorrect(challenge, new LineOrderAnswer(keysInOrder(indexes)))).isEqualTo(correct);
    }

    @Test
    void identicalLinesAreInterchangeable() {
        OrderLinesChallenge braces = GradingFixtures.build(GradingFixtures.orderLines(
                List.of("if (ok) {", "if (ready) {", "go();", "}", "}"), List.of()), OrderLinesChallenge.class);
        List<String> keys = new ArrayList<>(braces.getLines().stream().map(CodeLine::getLineKey).toList());
        keys.set(3, braces.getLines().get(4).getLineKey());
        keys.set(4, braces.getLines().get(3).getLineKey());
        assertThat(grader.isCorrect(braces, new LineOrderAnswer(keys))).isTrue();
    }

    @Test
    void theKeysMustBeExactlyTheChallengesKeys() {
        List<String> keys = keysInOrder(0, 1, 2, 3);
        List<List<String>> wrongShapes = List.of(
                keys.subList(0, 3),
                List.of(keys.get(0), keys.get(0), keys.get(2), keys.get(3)),
                List.of(keys.get(0), keys.get(1), keys.get(2), "zzzzzzzz"),
                List.of(keys.get(0), keys.get(1), keys.get(2), keys.get(3), keys.get(3)));
        for (List<String> shape : wrongShapes) {
            assertThatThrownBy(() -> grader.isCorrect(challenge, new LineOrderAnswer(shape)))
                    .isInstanceOfSatisfying(MarrowbyTealeException.class,
                            e -> assertThat(e.code()).isEqualTo(ProblemCode.ANSWER_SHAPE_MISMATCH));
        }
        assertThatThrownBy(() -> grader.isCorrect(challenge, new LineOrderAnswer(null)))
                .isInstanceOf(MarrowbyTealeException.class);
    }
}
