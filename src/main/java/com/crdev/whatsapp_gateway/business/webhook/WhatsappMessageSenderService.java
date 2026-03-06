package com.crdev.whatsapp_gateway.business.webhook;

import com.crdev.whatsapp_gateway.app.message.dto.request.SendMessageRequest;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class WhatsappMessageSenderService {

    private final RestClient.Builder restClientBuilder;

    @Value("${whatsapp.api.base-url}")
    private String baseUrl;

    @Value("${whatsapp.api.version}")
    private String apiVersion;

    public String send(TenantEntity tenant, SendMessageRequest request) {
        String url = baseUrl + "/" + apiVersion + "/" + tenant.getPhoneNumberId() + "/messages";
        String to = normalizePhoneNumber(request.getTo());

        Map<String, Object> body = buildMessageBody(to, request);

        try {
            Map<?, ?> response = restClientBuilder.build()
                    .post()
                    .uri(url)
                    .header("Authorization", "Bearer " + tenant.getAccessToken())
                    .body(body)
                    .retrieve()
                    .body(Map.class);

            String waMessageId = extractWaMessageId(response);
            log.info("[WhatsApp] Mensaje {} enviado a {} - tenant: {}, waMessageId: {}", request.getType(), to, tenant.getTenantKey(), waMessageId);
            return waMessageId;
        } catch (Exception e) {
            log.error("[WhatsApp] Error al enviar mensaje a {} - tenant: {}: {}", to, tenant.getTenantKey(), e.getMessage());
            throw new RuntimeException("Error al enviar mensaje de WhatsApp: " + e.getMessage(), e);
        }
    }

    public void markAsRead(TenantEntity tenant, String messageId) {
        String url = baseUrl + "/" + apiVersion + "/" + tenant.getPhoneNumberId() + "/messages";

        Map<String, Object> body = Map.of(
                "messaging_product", "whatsapp",
                "status", "read",
                "message_id", messageId
        );

        try {
            restClientBuilder.build()
                    .post()
                    .uri(url)
                    .header("Authorization", "Bearer " + tenant.getAccessToken())
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();

            log.info("[WhatsApp] Mensaje {} marcado como leído", messageId);
        } catch (Exception e) {
            log.warn("[WhatsApp] No se pudo marcar como leído el mensaje {}: {}", messageId, e.getMessage());
        }
    }

    private Map<String, Object> buildMessageBody(String to, SendMessageRequest request) {
        Map<String, Object> body = new HashMap<>();
        body.put("messaging_product", "whatsapp");
        body.put("recipient_type", "individual");
        body.put("to", to);
        body.put("type", request.getType().name().toLowerCase());

        switch (request.getType()) {
            case TEXT -> body.put("text", Map.of(
                    "preview_url", false,
                    "body", request.getText()
            ));
            case IMAGE -> body.put("image", buildMediaBody(request.getMediaUrl(), request.getCaption(), null));
            case VIDEO -> body.put("video", buildMediaBody(request.getMediaUrl(), request.getCaption(), null));
            case AUDIO -> body.put("audio", Map.of("link", request.getMediaUrl()));
            case DOCUMENT -> body.put("document", buildMediaBody(
                    request.getMediaUrl(), request.getCaption(), request.getFilename()
            ));
            case TEMPLATE -> body.put("template", Map.of(
                    "name", request.getTemplateName(),
                    "language", Map.of("code", request.getLanguageCode() != null ? request.getLanguageCode() : "es"),
                    "components", request.getTemplateComponents() != null ? request.getTemplateComponents() : List.of()
            ));
            case INTERACTIVE -> body.put("interactive", request.getInteractive());
            case REACTION -> body.put("reaction", Map.of(
                    "message_id", request.getReactionMessageId(),
                    "emoji", request.getEmoji()
            ));
        }

        return body;
    }

    private Map<String, Object> buildMediaBody(String url, String caption, String filename) {
        Map<String, Object> media = new HashMap<>();
        media.put("link", url);
        if (caption != null) media.put("caption", caption);
        if (filename != null) media.put("filename", filename);
        return media;
    }

    // Meta responde: {"messages": [{"id": "wamid.xxx"}], ...}
    @SuppressWarnings("unchecked")
    private String extractWaMessageId(Map<?, ?> response) {
        if (response == null) return null;
        Object messages = response.get("messages");
        if (messages instanceof List<?> list && !list.isEmpty()) {
            Object first = list.get(0);
            if (first instanceof Map<?, ?> msg) {
                Object id = msg.get("id");
                return id != null ? id.toString() : null;
            }
        }
        return null;
    }

    // México: WhatsApp envía el 'from' con formato legacy 521XXXXXXXXXX (13 dígitos).
    // La API de envío requiere 52XXXXXXXXXX (12 dígitos). Se elimina el '1' intermedio.
    private String normalizePhoneNumber(String phone) {
        if (phone != null && phone.startsWith("521") && phone.length() == 13) {
            return "52" + phone.substring(3);
        }
        return phone;
    }
}
