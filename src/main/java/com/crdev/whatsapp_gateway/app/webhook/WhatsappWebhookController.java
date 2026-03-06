package com.crdev.whatsapp_gateway.app.webhook;

import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappWebhookPayloadDto;
import com.crdev.whatsapp_gateway.business.webhook.usecases.ProcessWhatsappWebhookUseCase;
import com.crdev.whatsapp_gateway.business.webhook.usecases.VerifyWhatsappWebhookUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/webhook/whatsapp")
@RequiredArgsConstructor
public class WhatsappWebhookController {

    private final VerifyWhatsappWebhookUseCase verifyWebhookUseCase;
    private final ProcessWhatsappWebhookUseCase processWebhookUseCase;

    /**
     * Meta llama a este endpoint para verificar el webhook.
     * Se configura una sola vez en el Meta Developer Console.
     * El verify_token se define en application.properties (WHATSAPP_WEBHOOK_VERIFY_TOKEN).
     */
    @GetMapping
    public ResponseEntity<String> verify(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String verifyToken,
            @RequestParam("hub.challenge") String challenge) {
        return verifyWebhookUseCase.execute(mode, verifyToken, challenge);
    }

    /**
     * Meta envía todos los eventos aquí (mensajes y estados de todos los tenants).
     * El tenant se resuelve internamente por phone_number_id del payload.
     * Siempre responde 200 OK para evitar reintentos de Meta.
     */
    @PostMapping
    public ResponseEntity<Void> receive(@RequestBody WhatsappWebhookPayloadDto payload) {
        try {
            processWebhookUseCase.execute(payload);
        } catch (Exception e) {
            log.error("[Webhook] Error al procesar evento: {}", e.getMessage(), e);
        }
        return ResponseEntity.ok().build();
    }
}
