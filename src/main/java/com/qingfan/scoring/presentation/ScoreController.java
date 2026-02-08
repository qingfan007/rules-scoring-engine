package com.qingfan.scoring.presentation;

import com.fasterxml.jackson.databind.JsonNode;
import com.qingfan.scoring.application.GetScoreResultUseCase;
import com.qingfan.scoring.application.ScoreEventUseCase;
import com.qingfan.scoring.common.AppKeysProperties;
import com.qingfan.scoring.common.Errors;
import com.qingfan.scoring.domain.model.ScoreResult;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
public class ScoreController {

    private static final String APP_KEY_HEADER = "X-APP-Key";

    private final ScoreEventUseCase scoreEventUseCase;
    private final GetScoreResultUseCase getScoreResultUseCase;
    private final AppKeysProperties appKeysProperties;

    /**
     * POST /events/score
     * Body:
     * {
     * "event_id": "evt-001",
     * "payload": { ... }
     * }
     */
    @PostMapping("/events/score")
    public ResponseEntity<ScoreResult> score(
            @RequestHeader(value = APP_KEY_HEADER) String appKey,
            @RequestBody JsonNode body
    ) {
        String tenantId = resolveTenant(appKey);

        if (body == null || body.isNull()) {
            throw Errors.invalidRequest("Missing request body");
        }

        String eventId = readText(body, "event_id");
        JsonNode payload = body.get("payload");

        ScoreResult result = scoreEventUseCase.execute(tenantId, eventId, payload);
        return ResponseEntity.ok(result);
    }

    /**
     * GET /scores/{eventId}
     */
    @GetMapping("/scores/{eventId}")
    public ResponseEntity<ScoreResult> getScore(
            @RequestHeader(value = APP_KEY_HEADER) String appKey,
            @PathVariable String eventId
    ) {
        String tenantId = resolveTenant(appKey);
        ScoreResult result = getScoreResultUseCase.execute(tenantId, eventId);
        return ResponseEntity.ok(result);
    }

    // ===== helpers =====

    private String resolveTenant(String appKey) {
        if (!StringUtils.hasText(appKey)) {
            throw Errors.unauthorized("Missing X-APP-Key");
        }
        String tenantId = appKeysProperties.getMap().get(appKey);
        if (!StringUtils.hasText(tenantId)) {
            throw Errors.unauthorized("Invalid X-APP-Key");
        }
        return tenantId;
    }

    private String readText(JsonNode body, String field) {
        JsonNode node = body.get(field);
        if (node == null || node.isNull() || !node.isTextual() || node.asText().isBlank()) {
            throw Errors.invalidRequest("Missing or invalid field: " + field);
        }
        return node.asText();
    }


}
