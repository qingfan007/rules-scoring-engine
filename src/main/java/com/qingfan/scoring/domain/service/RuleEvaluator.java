package com.qingfan.scoring.domain.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.qingfan.scoring.common.Errors;
import com.qingfan.scoring.common.JsonUtils;
import org.springframework.stereotype.Component;

@Component
public class RuleEvaluator {

    public boolean evaluate(JsonNode eventRoot, JsonNode conditionNode) {
        if (conditionNode == null || conditionNode.isNull()) {
            throw Errors.invalidRuleFormat("condition is missing");
        }

        String field = text(conditionNode, "field");
        String operator = text(conditionNode, "operator");

        JsonNode actualNode = JsonUtils.readPath(eventRoot, field);

        return switch (operator) {
            case "EQUALS" -> evalEquals(actualNode, conditionNode.get("value"));
            case "IN" -> evalIn(actualNode, conditionNode.get("value"));
            case "BETWEEN" -> evalBetween(actualNode, conditionNode.get("min"), conditionNode.get("max"));
            case "GTE" -> evalGte(actualNode, conditionNode.get("value"));
            default -> throw Errors.invalidRuleFormat("Unsupported operator: " + operator);
        };
    }

    private boolean evalEquals(JsonNode actual, JsonNode expected) {
        if (actual == null || expected == null) return false;

        // Compare by type: number -> number, boolean -> boolean, else string
        if (actual.isNumber() && expected.isNumber()) {
            return actual.decimalValue().compareTo(expected.decimalValue()) == 0;
        }
        if (actual.isBoolean() && expected.isBoolean()) {
            return actual.asBoolean() == expected.asBoolean();
        }
        return actual.asText().equals(expected.asText());
    }

    private boolean evalIn(JsonNode actual, JsonNode listNode) {
        if (actual == null || listNode == null || !listNode.isArray()) return false;
        String actualText = actual.asText();

        for (JsonNode v : listNode) {
            if (actualText.equals(v.asText())) return true;
        }
        return false;
    }

    private boolean evalBetween(JsonNode actual, JsonNode min, JsonNode max) {
        if (actual == null || min == null || max == null) return false;
        if (!actual.isNumber()) return false;

        var x = actual.decimalValue();
        var lo = min.decimalValue();
        var hi = max.decimalValue();

        return x.compareTo(lo) >= 0 && x.compareTo(hi) <= 0;
    }

    private boolean evalGte(JsonNode actual, JsonNode threshold) {
        if (actual == null || threshold == null) return false;
        if (!actual.isNumber()) return false;

        return actual.decimalValue().compareTo(threshold.decimalValue()) >= 0;
    }

    private String text(JsonNode node, String field) {
        JsonNode v = node.get(field);
        if (v == null || v.isNull() || v.asText().isBlank()) {
            throw Errors.invalidRuleFormat("Missing field: " + field);
        }
        return v.asText();
    }


}
