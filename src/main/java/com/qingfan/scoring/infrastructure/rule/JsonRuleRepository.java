package com.qingfan.scoring.infrastructure.rule;

import com.fasterxml.jackson.databind.JsonNode;
import com.qingfan.scoring.common.Errors;
import com.qingfan.scoring.common.JsonUtils;
import com.qingfan.scoring.infrastructure.persistence.entity.RuleSetEntity;
import com.qingfan.scoring.infrastructure.persistence.repo.RuleSetJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

@Component
@RequiredArgsConstructor
public class JsonRuleRepository {

    private final RuleSetJpaRepository ruleSetJpaRepository;

    @Value("${scoring.rules.resource:classpath:rules/rules-v1.json}")
    private Resource rulesResource;

    /**
     * Loads rules JSON from resource and ensures a snapshot exists in DB.
     * Returns the parsed JsonNode (caller can map it to domain Rule later).
     */
    public LoadedRuleSet loadAndEnsureSnapshot() {
        String json = readResourceAsString(rulesResource);
        JsonNode root = JsonUtils.parseTree(json);

        String version = root.path("version").asText(null);
        if (version == null || version.isBlank()) {
            throw Errors.invalidRuleFormat("missing required field: version");
        }

        String hash = sha256Hex(json);

        // Ensure snapshot exists (version + hash)
        ruleSetJpaRepository.findByVersionAndContentHash(version, hash)
                .orElseGet(() -> ruleSetJpaRepository.save(RuleSetEntity.builder()
                        .version(version)
                        .contentHash(hash)
                        .contentJson(json)
                        .build()));

        return new LoadedRuleSet(version, hash, root, json);
    }

    private String readResourceAsString(Resource resource) {
        try (InputStream is = resource.getInputStream()) {
            byte[] bytes = is.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw Errors.internalError("Failed to read rules resource: " + e.getMessage());
        }
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw Errors.internalError("Failed to hash rules content: " + e.getMessage());
        }
    }

    public record LoadedRuleSet(
            String version,
            String hash,
            JsonNode root,
            String rawJson
    ) {
    }


}
