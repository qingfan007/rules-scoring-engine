package com.qingfan.scoring.application;

import com.fasterxml.jackson.databind.JsonNode;
import com.qingfan.scoring.common.Errors;
import com.qingfan.scoring.domain.model.ScoreResult;
import com.qingfan.scoring.domain.service.ConfidenceCalculator;
import com.qingfan.scoring.domain.service.ScoringEngine;
import com.qingfan.scoring.infrastructure.idempotency.EventDeduplicator;
import com.qingfan.scoring.infrastructure.persistence.ScoreStoreJpaImpl;
import com.qingfan.scoring.infrastructure.rule.JsonRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class ScoreEventUseCase {

    private final EventDeduplicator eventDeduplicator;
    private final JsonRuleRepository ruleRepository;
    private final ScoringEngine scoringEngine;
    private final ConfidenceCalculator confidenceCalculator;
    private final ScoreStoreJpaImpl scoreStore;

    public ScoreResult execute(String tenantId, String eventId, JsonNode payload) {
        if (tenantId == null || tenantId.isBlank()) throw Errors.invalidRequest("Missing tenant");
        if (eventId == null || eventId.isBlank()) throw Errors.invalidRequest("Missing event_id");
        if (payload == null || payload.isNull()) throw Errors.invalidRequest("Missing payload");

        // Hash canonical JSON for idempotency
        boolean isNew = eventDeduplicator.registerOrValidate(tenantId, eventId, payload);

        if (!isNew) {
            // idempotent replay -> return stored result
            return scoreStore.getByTenantIdAndEventId(tenantId, eventId);
        }

        // load active ruleset snapshot (version + hash + json)
        JsonRuleRepository.LoadedRuleSet snap = ruleRepository.loadAndEnsureSnapshot();

        // score + explainability
        ScoringEngine.ScoringOutput scoringOut = scoringEngine.score(payload, snap.root());

        // confidence (evidence affects confidence only)
        ConfidenceCalculator.ConfidenceOutput confOut = confidenceCalculator.calculate(payload, snap.root());

        ScoreResult result = new ScoreResult(
                eventId,
                tenantId,
                snap.version(),
                scoringOut.score(),
                confOut.confidence(),
                scoringOut.explainability(),
                LocalDateTime.now()
        );

        scoreStore.upsertIdempotent(
                tenantId,
                eventId,
                payload.toString(),
                result,
                snap.version(),
                snap.hash()
        );
        return result;
    }


}
