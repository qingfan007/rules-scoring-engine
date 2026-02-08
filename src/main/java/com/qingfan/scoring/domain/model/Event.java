package com.qingfan.scoring.domain.model;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;

/**
 * Immutable business fact to be scored.
 * Event is input truth: do NOT put score/confidence here.
 */

@Getter
public final class Event {

    private final String eventId;
    private final String tenantId;
    private final LocalDateTime occurredAt;
    private final Map<String, Object> payload;

    public Event(String eventId, String tenantId, LocalDateTime occurredAt, Map<String, Object> payload) {
        this.eventId = Objects.requireNonNull(eventId, "eventId");
        this.tenantId = Objects.requireNonNull(tenantId, "tenantId");
        this.occurredAt = occurredAt == null ? LocalDateTime.now() : occurredAt;
        this.payload = Objects.requireNonNull(payload, "payload");
    }


}
