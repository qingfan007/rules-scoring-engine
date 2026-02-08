package com.qingfan.scoring.infrastructure.persistence.repo;

import com.qingfan.scoring.infrastructure.persistence.entity.EventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EventJpaRepository extends JpaRepository<EventEntity, Long> {

    Optional<EventEntity> findByTenantIdAndEventId(String tenantId, String eventId);

}
