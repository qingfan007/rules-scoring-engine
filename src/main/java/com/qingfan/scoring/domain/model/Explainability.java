package com.qingfan.scoring.domain.model;

import lombok.Getter;

import java.util.List;
import java.util.Objects;

/**
 * Explainability answers: "why this score & confidence?"
 * - reasons: human-readable reasons for scoring
 * - flags: risk / anomalies
 * - appliedRules: optional structured details for audit/debug
 */

@Getter
public final class Explainability {
    private final List<String> reasons;
    private final List<String> flags;
    private final List<AppliedRule> appliedRules;

    public Explainability(List<String> reasons, List<String> flags, List<AppliedRule> appliedRules) {
        this.reasons = reasons == null ? List.of() : List.copyOf(reasons);
        this.flags = flags == null ? List.of() : List.copyOf(flags);
        this.appliedRules = appliedRules == null ? List.of() : List.copyOf(appliedRules);
    }

    @Getter
    public static final class AppliedRule {

        private final String ruleId;
        private final int weight;
        private final String reason;

        public AppliedRule(String ruleId, int weight, String reason) {
            this.ruleId = Objects.requireNonNull(ruleId, "ruleId");
            this.weight = weight;
            this.reason = reason == null ? "" : reason;
        }

    }

}
