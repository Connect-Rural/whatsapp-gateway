package com.crdev.whatsapp_gateway.business.automation;

import com.crdev.whatsapp_gateway.app.message.dto.request.SendMessageRequest;
import com.crdev.whatsapp_gateway.business.automation.context.ExecutionContext;
import com.crdev.whatsapp_gateway.business.message.usecases.SendMessageUseCase;
import com.crdev.whatsapp_gateway.data.message.MessageType;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import com.crdev.whatsapp_gateway.data.tenant.TenantRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * Executes an ACTION node.
 *
 * <p>Currently supported action types:
 * <ul>
 *   <li>{@code SEND_MESSAGE} — sends a WhatsApp message back to the original sender.</li>
 * </ul>
 *
 * <p>SEND_MESSAGE config JSON example (TEXT):
 * <pre>{@code
 * {
 *   "actionType":   "SEND_MESSAGE",
 *   "messageType":  "TEXT",
 *   "text":         "Hola, ¿en qué te puedo ayudar?"
 * }
 * }</pre>
 *
 * <p>SEND_MESSAGE config JSON example (IMAGE):
 * <pre>{@code
 * {
 *   "actionType":  "SEND_MESSAGE",
 *   "messageType": "IMAGE",
 *   "mediaUrl":    "https://example.com/image.jpg",
 *   "caption":     "Mira esto"
 * }
 * }</pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ActionExecutor {

    private final SendMessageUseCase sendMessageUseCase;
    private final TenantRepository tenantRepository;
    private final ObjectMapper objectMapper;

    public void execute(String configJson, ExecutionContext ctx) {
        try {
            Map<String, Object> config = objectMapper.readValue(
                    configJson, new TypeReference<>() {});

            String actionType = (String) config.getOrDefault("actionType", "");

            if ("SEND_MESSAGE".equalsIgnoreCase(actionType)) {
                sendMessage(config, ctx);
            } else if ("SET_VARIABLE".equalsIgnoreCase(actionType)) {
                setVariable(config, ctx);
            } else {
                log.warn("[ActionExecutor] Unknown actionType '{}' — skipping node", actionType);
            }

        } catch (Exception e) {
            log.error("[ActionExecutor] Error executing action config '{}': {}", configJson, e.getMessage(), e);
        }
    }

    // --------------------------------------------------------------------- //

    private void sendMessage(Map<String, Object> config, ExecutionContext ctx) {
        TenantEntity tenant = tenantRepository
                .findByTenantKeyAndActiveTrue(ctx.getTenantKey())
                .orElseThrow(() -> new IllegalStateException(
                        "Tenant not found or inactive: " + ctx.getTenantKey()));

        String messageTypeRaw = (String) config.getOrDefault("messageType", "TEXT");
        MessageType messageType = MessageType.valueOf(messageTypeRaw.toUpperCase());

        SendMessageRequest request = new SendMessageRequest();
        request.setTo(ctx.getUserId());
        request.setType(messageType);

        switch (messageType) {
            case TEXT -> request.setText((String) config.get("text"));
            case IMAGE, VIDEO -> {
                request.setMediaUrl((String) config.get("mediaUrl"));
                request.setCaption((String) config.get("caption"));
            }
            case DOCUMENT -> {
                request.setMediaUrl((String) config.get("mediaUrl"));
                request.setCaption((String) config.get("caption"));
                request.setFilename((String) config.get("filename"));
            }
            case AUDIO -> request.setMediaUrl((String) config.get("mediaUrl"));
            default -> log.warn("[ActionExecutor] SEND_MESSAGE with type {} is not fully supported in automation", messageType);
        }

        log.info("[ActionExecutor] Enviando {} a {} - tenant: {}", messageType, ctx.getUserId(), ctx.getTenantKey());
        sendMessageUseCase.execute(tenant, request);
        log.info("[ActionExecutor] SEND_MESSAGE enviado a {} - tenant: {}", ctx.getUserId(), ctx.getTenantKey());
    }

    /**
     * Stores a value in {@link ExecutionContext#getVariables()} for use by downstream nodes.
     *
     * <p>Config JSON example:
     * <pre>{@code {"actionType": "SET_VARIABLE", "key": "intentos", "value": "1"}}</pre>
     */
    private void setVariable(Map<String, Object> config, ExecutionContext ctx) {
        String key   = (String) config.get("key");
        Object value = config.get("value");

        if (key == null || key.isBlank()) {
            log.warn("[ActionExecutor] SET_VARIABLE: 'key' es obligatorio en el config");
            return;
        }

        ctx.getVariables().put(key, value);
        log.info("[ActionExecutor] SET_VARIABLE '{}' = '{}' — tenant: {}", key, value, ctx.getTenantKey());
    }
}
