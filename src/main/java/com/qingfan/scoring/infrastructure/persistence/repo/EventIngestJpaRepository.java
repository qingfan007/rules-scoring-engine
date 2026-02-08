package com.qingfan.scoring.infrastructure.persistence.repo;

import com.qingfan.scoring.infrastructure.persistence.entity.EventIngestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventIngestJpaRepository extends JpaRepository<EventIngestEntity, Long> {

    Optional<EventIngestEntity> findByTenantIdAndEventId(String tenantId, String eventId);

}
