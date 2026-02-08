package com.qingfan.scoring.domain.model;

import lombok.Getter;

import java.util.Objects;

/**
 * Config-driven deterministic rule definition (data, not code).
 */

@Getter
public final class Rule {

    private final String id;
    private final String description;

    /**
     * A simple "field + operator + value" style condition definition.
     * Keep it as data so rules can change without code changes.
     */
    private final Condition condition;

    /**
     * Weight contributes to SCORE (0-100).
     */
    private final int weight;

    /**
     * Human-readable explanation shown when the rule is applied.
     */
    private final String reason;

    public Rule(String id, String description, Condition condition, int weight, String reason) {
        this.id = Objects.requireNonNull(id, "id");
        this.description = description == null ? "" : description;
        this.condition = Objects.requireNonNull(condition, "condition");
        this.weight = weight;
        this.reason = reason == null ? "" : reason;
    }

    /**
     * Minimal condition object. Keep it in the same file for speed,
     * or move to its own Condition.java if you prefer.
     */
    @Getter
    public static final class Condition {
        private final String field;     // e.g. "entity.type"
        private final Operator operator; // EQUALS / IN / BETWEEN...
        private final Object value;     // can be String/Number/List/etc.
        private final Object min;       // for BETWEEN
        private final Object max;       // for BETWEEN

        private Condition(String field, Operator operator, Object value, Object min, Object max) {
            this.field = Objects.requireNonNull(field, "field");
            this.operator = Objects.requireNonNull(operator, "operator");
            this.value = value;
            this.min = min;
            this.max = max;
        }

        public static Condition equalsTo(String field, Object value) {
            return new Condition(field, Operator.EQUALS, value, null, null);
        }

        public static Condition in(String field, Object value) {
            return new Condition(field, Operator.IN, value, null, null);
        }

        public static Condition between(String field, Object min, Object max) {
            return new Condition(field, Operator.BETWEEN, null, min, max);
        }

    }

    public enum Operator {
        EQUALS,
        IN,
        BETWEEN,
        GTE,
        LTE
    }

}
