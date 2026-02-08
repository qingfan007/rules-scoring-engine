package com.qingfan.scoring.common;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public final class Errors {

    private Errors() {
    }

    // ========= Common =========
    public static RuntimeException invalidRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }

    public static RuntimeException unauthorized(String message) {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, message);
    }

    public static RuntimeException forbidden(String message) {
        return new ResponseStatusException(HttpStatus.FORBIDDEN, message);
    }

    public static RuntimeException notFound(String message) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, message);
    }

    public static RuntimeException conflict(String message) {
        return new ResponseStatusException(HttpStatus.CONFLICT, message);
    }

    public static RuntimeException internalError(String message) {
        return new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, message);
    }

    // ========= Event / Idempotency =========
    public static RuntimeException eventNotFound(String tenantId, String eventId) {
        return notFound(String.format("Event not found. tenantId=%s, eventId=%s", tenantId, eventId));
    }

    public static RuntimeException scoreNotFound(String tenantId, String eventId) {
        return notFound(String.format("Score result not found. tenantId=%s, eventId=%s", tenantId, eventId));
    }

    public static RuntimeException idempotencyConflict(String tenantId, String eventId) {
        return conflict(String.format(
                "Idempotency conflict: same eventId with different payload. tenantId=%s, eventId=%s",
                tenantId, eventId
        ));
    }

    // ========= Rules =========
    public static RuntimeException ruleSetNotFound(String version) {
        return notFound("Rule set not found for version: " + version);
    }

    public static RuntimeException invalidRuleFormat(String details) {
        return invalidRequest("Invalid rule format: " + details);
    }

}
