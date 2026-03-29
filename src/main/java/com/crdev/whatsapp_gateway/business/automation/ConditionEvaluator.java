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
 * <h3>Config fields</h3>
 * <ul>
 *   <li>{@code operator} — {@code contains} (default), {@code equals}, {@code starts_with},
 *       {@code ends_with}, {@code not_contains}, {@code is_empty}, {@code variable_equals},
 *       {@code variable_contains}.</li>
 *   <li>{@code keyword}  — value to compare against the message text (all operators except variable_*).</li>
 *   <li>{@code variable} — name of the variable in {@code ExecutionContext.variables}
 *       (required for {@code variable_equals} and {@code variable_contains}).</li>
 * </ul>
 *
 * <h3>Examples</h3>
 * <pre>{@code
 * // Message-based
 * {"operator": "contains",         "keyword": "hola"}
 * {"operator": "equals",           "keyword": "menu"}
 * {"operator": "starts_with",      "keyword": "quiero"}
 * {"operator": "ends_with",        "keyword": "gracias"}
 * {"operator": "not_contains",     "keyword": "cancelar"}
 * {"operator": "is_empty"}
 *
 * // Variable-based
 * {"operator": "variable_equals",   "variable": "intentos", "keyword": "3"}
 * {"operator": "variable_contains", "variable": "respuesta", "keyword": "si"}
 * }</pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ConditionEvaluator {

    private final ObjectMapper objectMapper;

    public boolean evaluate(String configJson, ExecutionContext ctx) {
        try {
            Map<String, String> config = objectMapper.readValue(
                    configJson, new TypeReference<>() {});

            String operator = config.getOrDefault("operator", "contains").toLowerCase();
            String keyword  = config.getOrDefault("keyword", "");
            String kw       = keyword.toLowerCase();

            boolean result = switch (operator) {
                case "equals"      -> message(ctx).equals(kw);
                case "starts_with" -> message(ctx).startsWith(kw);
                case "ends_with"   -> message(ctx).endsWith(kw);
                case "not_contains"-> !message(ctx).contains(kw);
                case "is_empty"    -> message(ctx).isBlank();
                case "variable_equals" -> {
                    String varValue = variableAsString(config.get("variable"), ctx);
                    yield varValue.equalsIgnoreCase(kw);
                }
                case "variable_contains" -> {
                    String varValue = variableAsString(config.get("variable"), ctx);
                    yield varValue.toLowerCase().contains(kw);
                }
                default -> message(ctx).contains(kw); // "contains"
            };

            log.debug("[ConditionEvaluator] operator={} keyword='{}' → {}", operator, keyword, result);
            return result;

        } catch (Exception e) {
            log.error("[ConditionEvaluator] Error evaluating condition config '{}': {}", configJson, e.getMessage());
            return false;
        }
    }

    // --------------------------------------------------------------------- //

    private String message(ExecutionContext ctx) {
        return ctx.getMessage() != null ? ctx.getMessage().toLowerCase() : "";
    }

    private String variableAsString(String varName, ExecutionContext ctx) {
        if (varName == null || varName.isBlank()) return "";
        Object value = ctx.getVariables().get(varName);
        return value != null ? value.toString() : "";
    }
}
