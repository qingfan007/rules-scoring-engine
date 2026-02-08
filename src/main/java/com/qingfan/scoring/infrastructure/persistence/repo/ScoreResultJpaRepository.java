package com.qingfan.scoring.infrastructure.persistence.repo;

import com.qingfan.scoring.infrastructure.persistence.entity.ScoreResultEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ScoreResultJpaRepository extends JpaRepository<ScoreResultEntity, Long> {

    Optional<ScoreResultEntity> findByTenantIdAndEventId(String tenantId, String eventId);

}
