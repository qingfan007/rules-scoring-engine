package com.qingfan.scoring.common;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public final class JsonUtils {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private JsonUtils() {
    }

    // ========= Serialize =========
    public static String toJson(Object value) {
        try {
            return OBJECT_MAPPER.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            throw Errors.internalError("Failed to serialize object to JSON: " + e.getMessage());
        }
    }

    // ========= keep order =========
    public static String canonicalJson(JsonNode node) {
        try {
            ObjectMapper mapper = new ObjectMapper();
            mapper.configure(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS, true);
            mapper.configure(MapperFeature.SORT_PROPERTIES_ALPHABETICALLY, true);

            return mapper.writeValueAsString(node);
        } catch (Exception e) {
            throw Errors.internalError("Failed to canonicalize JSON: " + e.getMessage());
        }
    }

    // ========= Deserialize =========
    public static <T> T fromJson(String json, Class<T> clazz) {
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (Exception e) {
            throw Errors.invalidRuleFormat(e.getMessage());
        }
    }

    // ========= Tree / Dynamic =========
    public static JsonNode parseTree(String json) {
        try {
            return OBJECT_MAPPER.readTree(json);
        } catch (Exception e) {
            throw Errors.invalidRuleFormat("Invalid JSON structure: " + e.getMessage());
        }
    }

    // ========= Field Access =========

    /**
     * Safely read nested field using dot notation.
     * Example: "entity.type", "attachments.count"
     */
    public static JsonNode readPath(JsonNode root, String path) {
        String[] parts = path.split("\\.");
        JsonNode current = root;

        for (String part : parts) {
            if (current == null || current.isMissingNode()) {
                return null;
            }
            current = current.get(part);
        }
        return current;
    }

    // ========= Hash =========
    public static String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder(hashBytes.length * 2);
            for (byte b : hashBytes) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();

        } catch (NoSuchAlgorithmException e) {
            // Should never happen for SHA-256
            throw Errors.internalError("SHA-256 algorithm not available");
        }
    }

}
