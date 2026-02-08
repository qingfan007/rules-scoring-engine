package com.qingfan.scoring.infrastructure.persistence;

import com.qingfan.scoring.common.Errors;
import com.qingfan.scoring.common.JsonUtils;
import com.qingfan.scoring.domain.model.Explainability;
import com.qingfan.scoring.domain.model.ScoreResult;
import com.qingfan.scoring.infrastructure.persistence.entity.EventEntity;
import com.qingfan.scoring.infrastructure.persistence.entity.ScoreResultEntity;
import com.qingfan.scoring.infrastructure.persistence.repo.EventJpaRepository;
import com.qingfan.scoring.infrastructure.persistence.repo.ScoreResultJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ScoreStoreJpaImpl {

    private final EventJpaRepository eventJpaRepository;
    private final ScoreResultJpaRepository scoreResultJpaRepository;

    /**
     * Idempotency strategy (MVP):
     * - If a score result already exists for (tenantId, eventId), return it directly.
     * - Else, persist the event if not exists, then persist score result.
     * <p>
     * Note: DB unique constraints enforce correctness.
     */
    @Transactional
    public ScoreResult upsertIdempotent(
            String tenantId,
            String eventId,
            String eventPayloadJson,
            ScoreResult domainResult,
            String ruleVersion,
            String ruleHash
    ) {
        // If already scored -> return (idempotent behavior)
        Optional<ScoreResultEntity> existing = scoreResultJpaRepository.findByTenantIdAndEventId(tenantId, eventId);
        if (existing.isPresent()) {
            return toDomain(existing.get());
        }

        // Ensure event stored (audit + future replay)
        eventJpaRepository.findByTenantIdAndEventId(tenantId, eventId)
                .orElseGet(() -> eventJpaRepository.save(EventEntity.builder()
                        .tenantId(tenantId)
                        .eventId(eventId)
                        .payloadJson(eventPayloadJson)
                        .build()));

        // Save new result
        String explainabilityJson = JsonUtils.toJson(domainResult.getExplainability());
        ScoreResultEntity saved = scoreResultJpaRepository.save(
                ScoreResultEntity.builder()
                        .tenantId(tenantId)
                        .eventId(eventId)
                        .score(domainResult.getScore())
                        .confidence(domainResult.getConfidence())
                        .explainabilityJson(explainabilityJson)
                        .ruleVersion(ruleVersion)
                        .ruleHash(ruleHash)
                        .build()
        );

        return toDomain(saved);
    }

    @Transactional(readOnly = true)
    public ScoreResult getByTenantIdAndEventId(String tenantId, String eventId) {
        ScoreResultEntity entity = scoreResultJpaRepository.findByTenantIdAndEventId(tenantId, eventId)
                .orElseThrow(() -> Errors.scoreNotFound(tenantId, eventId));
        return toDomain(entity);
    }

    private ScoreResult toDomain(ScoreResultEntity e) {
        // explainabilityJson -> Explainability
        var explainability = (e.getExplainabilityJson() == null || e.getExplainabilityJson().isBlank())
                ? null
                : JsonUtils.fromJson(e.getExplainabilityJson(), Explainability.class);

        return new ScoreResult(
                e.getEventId(),
                e.getTenantId(),
                e.getRuleVersion(),
                e.getScore(),
                e.getConfidence(),
                explainability,
                e.getCreatedAt()
        );
    }


}
