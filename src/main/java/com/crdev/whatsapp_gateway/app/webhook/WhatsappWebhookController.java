package com.crdev.whatsapp_gateway.app.webhook;

import com.crdev.whatsapp_gateway.app.webhook.dto.request.WhatsappWebhookPayloadDto;
import com.crdev.whatsapp_gateway.business.webhook.usecases.ProcessWhatsappWebhookUseCase;
import com.crdev.whatsapp_gateway.business.webhook.usecases.VerifyWhatsappWebhookUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Webhook", description = "Endpoint de webhook de Meta WhatsApp Business API")
@Slf4j
@RestController
@RequestMapping("/api/webhook/whatsapp")
@RequiredArgsConstructor
public class WhatsappWebhookController {

    private final VerifyWhatsappWebhookUseCase verifyWebhookUseCase;
    private final ProcessWhatsappWebhookUseCase processWebhookUseCase;

    @Operation(
            summary = "Verificar webhook (Meta)",
            description = """
                    Endpoint de verificación llamado por Meta al registrar el webhook en el Meta Developer Console.
                    Meta envía un `hub.challenge` que el servidor devuelve si el `hub.verify_token` coincide
                    con `WHATSAPP_WEBHOOK_VERIFY_TOKEN` configurado en el servidor.

                    **Este endpoint es llamado exclusivamente por Meta, no por los tenants.**
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Token válido — devuelve el hub.challenge como texto plano"),
            @ApiResponse(responseCode = "403", description = "Token de verificación inválido")
    })
    @GetMapping
    public ResponseEntity<String> verify(
            @Parameter(description = "Debe ser `subscribe`", example = "subscribe", required = true)
            @RequestParam("hub.mode") String mode,
            @Parameter(description = "Token de verificación configurado en Meta Developer Console", required = true)
            @RequestParam("hub.verify_token") String verifyToken,
            @Parameter(description = "String de desafío enviado por Meta", required = true)
            @RequestParam("hub.challenge") String challenge) {
        return verifyWebhookUseCase.execute(mode, verifyToken, challenge);
    }

    @Operation(
            summary = "Recibir evento de Meta (webhook)",
            description = """
                    Meta envía todos los eventos de todos los tenants a este único endpoint.

                    El tenant se resuelve internamente a partir del campo `metadata.phone_number_id` del payload.

                    Siempre responde `200 OK` para evitar reintentos de Meta, incluso si ocurre un error interno.
                    Los mensajes recibidos se publican en RabbitMQ y se reenvían al `callback_url` del tenant.

                    **Este endpoint es llamado exclusivamente por Meta, no por los tenants.**
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Evento recibido y procesado (o encolado para reintento)")
    })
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
