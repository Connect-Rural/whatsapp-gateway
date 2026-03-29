package com.crdev.whatsapp_gateway.business.automation;

import com.crdev.whatsapp_gateway.business.automation.context.ExecutionContext;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Evaluates a CONDITION node's config against the current {@link ExecutionContext}.
 *
 * <p>Supported config fields:
 * <ul>
 *   <li>{@code operator} — one of {@code contains}, {@code equals}, {@code starts_with}, {@code ends_with}</li>
 *   <li>{@code keyword}  — the value to compare against the inbound message text</li>
 * </ul>
 *
 * <p>Config JSON example:
 * <pre>{@code {"operator": "contains", "keyword": "hola"}}</pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConditionEvaluator {

    private final ObjectMapper objectMapper;

    /**
     * @return {@code true} if the condition is satisfied, {@code false} otherwise
     */
    public boolean evaluate(String configJson, ExecutionContext ctx) {
        try {
            Map<String, String> config = objectMapper.readValue(
                    configJson, new TypeReference<>() {});

            String operator = config.getOrDefault("operator", "contains").toLowerCase();
            String keyword  = config.getOrDefault("keyword", "");
            String message  = ctx.getMessage() != null ? ctx.getMessage().toLowerCase() : "";
            String kw       = keyword.toLowerCase();

            boolean result = switch (operator) {
                case "equals"      -> message.equals(kw);
                case "starts_with" -> message.startsWith(kw);
                case "ends_with"   -> message.endsWith(kw);
                default            -> message.contains(kw);  // "contains"
            };

            log.debug("[ConditionEvaluator] operator={} keyword='{}' message='{}' → {}", operator, keyword, ctx.getMessage(), result);
            return result;

        } catch (Exception e) {
            log.error("[ConditionEvaluator] Error evaluating condition config '{}': {}", configJson, e.getMessage());
            return false;
        }
    }
}
