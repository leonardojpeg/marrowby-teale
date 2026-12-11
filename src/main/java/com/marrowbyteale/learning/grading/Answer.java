package com.marrowbyteale.learning.grading;

import java.util.List;

/**
 * A player's answer in stored terms (design §9.4): option indexes are positions in the challenge's stored list,
 * already mapped back from the shuffled view by the caller (§9.3), so graders never see display positions.
 */
public sealed interface Answer {

    /** Multiple choice: the 0-based index of the chosen option. */
    record OptionAnswer(int optionIndex) implements Answer {
    }

    /** Predict the output and fill in the blank: the typed text. */
    record TextAnswer(String text) implements Answer {
    }

    /** Spot the bug: the 1-based line the player pointed at and the 0-based index of the chosen fix. */
    record BugAnswer(int lineNumber, int fixIndex) implements Answer {
    }

    /** Order the lines: the line keys in the order the player put them. */
    record LineOrderAnswer(List<String> lineKeys) implements Answer {
    }
}
