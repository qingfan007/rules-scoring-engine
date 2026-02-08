package com.qingfan.scoring.domain.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.qingfan.scoring.common.Errors;
import com.qingfan.scoring.domain.model.Explainability;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ScoringEngine {

    private final RuleEvaluator ruleEvaluator;

    public ScoringEngine(RuleEvaluator ruleEvaluator) {
        this.ruleEvaluator = ruleEvaluator;
    }

    public ScoringOutput score(JsonNode eventRoot, JsonNode ruleSetRoot) {
        JsonNode scoringNode = ruleSetRoot.get("scoring");
        JsonNode rulesNode = ruleSetRoot.get("rules");

        if (scoringNode == null || rulesNode == null || !rulesNode.isArray()) {
            throw Errors.invalidRuleFormat("ruleset must contain scoring and rules[]");
        }

        int maxScore = scoringNode.path("maxScore").asInt(100);
        int baseScore = scoringNode.path("baseScore").asInt(0);

        int total = baseScore;

        List<String> reasons = new ArrayList<>();
        List<String> flags = new ArrayList<>();
        List<Explainability.AppliedRule> appliedRules = new ArrayList<>();

        for (JsonNode rule : rulesNode) {
            String ruleId = rule.path("id").asText();
            int weight = rule.path("weight").asInt(0);
            String reason = rule.path("reason").asText("");

            boolean matched = ruleEvaluator.evaluate(eventRoot, rule.get("condition"));

            if (matched) {
                total += weight;

                reasons.add(reason);
                appliedRules.add(
                        new Explainability.AppliedRule(ruleId, weight, reason)
                );
            }
        }

        // Conservative clamp
        if (total < 0) total = 0;
        if (total > maxScore) total = maxScore;

        Explainability explainability =
                new Explainability(reasons, flags, appliedRules);

        return new ScoringOutput(total, explainability);
    }

    public record ScoringOutput(int score, Explainability explainability) {
    }
}
