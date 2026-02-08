package com.qingfan.scoring.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "score_results",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"tenant_id", "event_id"})
        }
)
public class ScoreResultEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private String tenantId;

    @Column(name = "event_id", nullable = false)
    private String eventId;

    @Column(nullable = false)
    private Integer score;

    @Column(nullable = false)
    private Double confidence;

    @Column(name = "explainability", columnDefinition = "TEXT")
    private String explainabilityJson;

    @Column(name = "rule_version", nullable = false)
    private String ruleVersion;

    @Column(name = "rule_hash", nullable = false)
    private String ruleHash;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

}
