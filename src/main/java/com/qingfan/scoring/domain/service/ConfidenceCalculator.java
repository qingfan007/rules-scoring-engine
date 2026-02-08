package com.qingfan.scoring.domain.service;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ConfidenceCalculator {

    private final RuleEvaluator ruleEvaluator;

    public ConfidenceOutput calculate(JsonNode eventRoot, JsonNode ruleSetRoot) {
        JsonNode confidenceNode = ruleSetRoot.get("confidence");
        if (confidenceNode == null || confidenceNode.isNull()) {
            // default conservative
            return new ConfidenceOutput(0.5, List.of());
        }

        double max = confidenceNode.path("maxConfidence").asDouble(1.0);
        JsonNode evidenceRules = confidenceNode.get("evidenceRules");

        double confidence = 0.5; // conservative baseline
        List<String> evidenceReasons = new ArrayList<>();

        if (evidenceRules != null && evidenceRules.isArray()) {
            for (JsonNode ev : evidenceRules) {
                // Reuse evaluator by treating this evidence rule as a "condition"
                // evidenceRules format is compatible: field/operator/value
                boolean matched = ruleEvaluator.evaluate(eventRoot, ev);

                if (matched) {
                    double impact = ev.path("confidenceImpact").asDouble(0.0);
                    confidence += impact;

                    String reason = ev.path("reason").asText(null);
                    if (reason != null && !reason.isBlank()) {
                        evidenceReasons.add(reason);
                    }
                }
            }
        }

        if (confidence < 0.0) confidence = 0.0;
        if (confidence > max) confidence = max;

        return new ConfidenceOutput(confidence, evidenceReasons);
    }

    public record ConfidenceOutput(double confidence, List<String> evidenceReasons) {
    }

}
