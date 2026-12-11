package com.marrowbyteale.support;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import tools.jackson.databind.JsonNode;

/**
 * Builds the correct answer to a player's challenge view from the admin view of the same challenge, matching by
 * text the way a player would: the view's positions are shuffled, so the admin's stored indexes cannot be used.
 * The Bruno collection does the same in JavaScript (10-learning).
 */
public final class AnswerKeys {

    private AnswerKeys() {
    }

    public static Map<String, Object> correctAnswer(JsonNode admin, JsonNode view) {
        Map<String, Object> answer = new LinkedHashMap<>();
        switch (view.get("type").asString()) {
            case "MULTIPLE_CHOICE" -> answer.put("optionId", optionIdOf(view.get("options"), correctText(admin.get("options"))));
            case "WORKPLACE_SCENARIO" -> {
                String best = null;
                for (JsonNode option : admin.get("scenarioOptions")) {
                    if ("BEST".equals(option.get("tier").asString())) {
                        best = option.get("text").asString();
                    }
                }
                answer.put("optionId", optionIdOf(view.get("options"), best));
            }
            case "PREDICT_OUTPUT" -> answer.put("text", admin.get("expectedOutput").asString());
            case "FILL_IN_THE_BLANK" -> answer.put("text", admin.get("acceptedAnswers").get(0).asString());
            case "SPOT_THE_BUG" -> {
                answer.put("lineNumber", admin.get("buggyLine").asInt());
                answer.put("fixOptionId", optionIdOf(view.get("fixOptions"), correctText(admin.get("fixOptions"))));
            }
            case "ORDER_LINES" -> {
                List<String> keys = new ArrayList<>();
                Set<String> used = new HashSet<>();
                for (JsonNode line : admin.get("lines")) {
                    for (JsonNode shown : view.get("lines")) {
                        String key = shown.get("lineKey").asString();
                        if (!used.contains(key) && shown.get("text").asString().equals(line.get("text").asString())) {
                            used.add(key);
                            keys.add(key);
                            break;
                        }
                    }
                }
                answer.put("lineKeys", keys);
            }
            default -> throw new IllegalArgumentException(view.get("type").asString());
        }
        return answer;
    }

    /** A wrong answer of the right shape, for the gradable types with options. */
    public static Map<String, Object> wrongOption(JsonNode admin, JsonNode view) {
        String right = correctText(admin.get("options"));
        for (JsonNode option : view.get("options")) {
            if (!option.get("text").asString().equals(right)) {
                return Map.of("optionId", option.get("optionId").asInt());
            }
        }
        throw new IllegalStateException("No wrong option");
    }

    private static String correctText(JsonNode options) {
        for (JsonNode option : options) {
            if (option.get("correct").asBoolean()) {
                return option.get("text").asString();
            }
        }
        throw new IllegalStateException("No correct option");
    }

    private static int optionIdOf(JsonNode shown, String text) {
        for (JsonNode option : shown) {
            if (option.get("text").asString().equals(text)) {
                return option.get("optionId").asInt();
            }
        }
        throw new IllegalStateException("Option not shown: " + text);
    }
}
