package com.qingfan.scoring.domain.model;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Computed result snapshot: stable for (event + rulesetVersion).
 * This is what you persist and return.
 */

@Getter
public final class ScoreResult {

    private final String eventId;
    private final String tenantId;
    private final String ruleSetVersion;

    private final int score;           // 0..100
    private final double confidence;   // 0.0..1.0

    private final Explainability explainability;

    private final LocalDateTime computedAt;

    public ScoreResult(
            String eventId,
            String tenantId,
            String ruleSetVersion,
            int score,
            double confidence,
            Explainability explainability,
            LocalDateTime computedAt
    ) {
        this.eventId = Objects.requireNonNull(eventId, "eventId");
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId");
        this.ruleSetVersion = Objects.requireNonNull(ruleSetVersion, "ruleSetVersion");
        this.score = score;
        this.confidence = confidence;
        this.explainability = Objects.requireNonNull(explainability, "explainability");
        this.computedAt = computedAt == null ? LocalDateTime.now() : computedAt;
    }

}
