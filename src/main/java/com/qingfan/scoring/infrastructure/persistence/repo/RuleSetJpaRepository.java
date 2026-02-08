package com.qingfan.scoring.infrastructure.persistence.repo;

import com.qingfan.scoring.infrastructure.persistence.entity.RuleSetEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RuleSetJpaRepository extends JpaRepository<RuleSetEntity, Long> {

    Optional<RuleSetEntity> findByVersionAndContentHash(String version, String contentHash);

}
