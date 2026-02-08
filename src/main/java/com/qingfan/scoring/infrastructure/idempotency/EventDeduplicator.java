package com.qingfan.scoring.infrastructure.idempotency;

import com.fasterxml.jackson.databind.JsonNode;
import com.qingfan.scoring.common.Errors;
import com.qingfan.scoring.common.JsonUtils;
import com.qingfan.scoring.infrastructure.persistence.entity.EventIngestEntity;
import com.qingfan.scoring.infrastructure.persistence.repo.EventIngestJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EventDeduplicator {

    private final EventIngestJpaRepository repo;

    /**
     * @return true if this is a NEW event (should proceed scoring), false if duplicate (return stored result).
     * <p>
     * Strong idempotency:
     * - same (tenantId, eventId) + same payload => duplicate => false
     * - same (tenantId, eventId) + different payload => conflict => throw
     */
    public boolean registerOrValidate(String tenantId, String eventId, JsonNode payload) {
        String payloadHash = JsonUtils.sha256(JsonUtils.canonicalJson(payload));

        return repo.findByTenantIdAndEventId(tenantId, eventId)
                .map(existing -> {
                    if (!existing.getPayloadHash().equals(payloadHash)) {
                        throw Errors.idempotencyConflict(tenantId, eventId);
                    }
                    // duplicate
                    return false;
                })
                .orElseGet(() -> {
                    repo.save(EventIngestEntity.builder()
                            .tenantId(tenantId)
                            .eventId(eventId)
                            .payloadHash(payloadHash)
                            .build());
                    return true;
                });
    }


}
