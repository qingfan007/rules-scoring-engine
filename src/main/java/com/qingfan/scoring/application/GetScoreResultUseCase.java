package com.qingfan.scoring.application;

import com.qingfan.scoring.common.Errors;
import com.qingfan.scoring.domain.model.ScoreResult;
import com.qingfan.scoring.infrastructure.persistence.ScoreStoreJpaImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
public class GetScoreResultUseCase {

    private final ScoreStoreJpaImpl scoreStore;

    public ScoreResult execute(String tenantId, String eventId) {
        if (tenantId == null || tenantId.isBlank()) throw Errors.invalidRequest("Missing tenant");
        if (eventId == null || eventId.isBlank()) throw Errors.invalidRequest("Missing event_id");

        return scoreStore.getByTenantIdAndEventId(tenantId, eventId);
    }

}
