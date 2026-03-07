package com.crdev.whatsapp_gateway.app.message;

import com.crdev.whatsapp_gateway.app.exceptions.ApiErrorResponse;
import com.crdev.whatsapp_gateway.app.message.dto.request.SendMessageRequest;
import com.crdev.whatsapp_gateway.app.message.dto.response.MessageLogResponse;
import com.crdev.whatsapp_gateway.business.message.usecases.GetMessageHistoryUseCase;
import com.crdev.whatsapp_gateway.business.message.usecases.SendMessageUseCase;
import com.crdev.whatsapp_gateway.business.tenant.TenantService;
import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.UUID;

@Tag(name = "Messages", description = "Envío y consulta del historial de mensajes WhatsApp")
@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final SendMessageUseCase sendMessageUseCase;
    private final GetMessageHistoryUseCase getMessageHistoryUseCase;
    private final TenantService tenantService;

    @Operation(
            summary = "Enviar mensaje",
            description = """
                    Envía un mensaje de WhatsApp a través de la cuenta del tenant identificado por `appKey`.

                    **Tipos soportados y campos requeridos por tipo:**

                    | Tipo | Campos requeridos |
                    |------|-------------------|
                    | `TEXT` | `text` |
                    | `IMAGE` / `VIDEO` / `AUDIO` | `mediaUrl` |
                    | `DOCUMENT` | `mediaUrl`, `filename` |
                    | `TEMPLATE` | `templateName`, `languageCode` |
                    | `INTERACTIVE` | `interactive` |
                    | `REACTION` | `reactionMessageId`, `emoji` |

                    Solo se pueden enviar los tipos incluidos en `allowedMessageTypes` del tenant.
                    """
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Mensaje enviado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Tipo de mensaje no permitido o datos inválidos",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Tenant no encontrado para el appKey proporcionado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping("/send")
    public ResponseEntity<Void> send(
            @Parameter(description = "appKey del tenant (igual al tenantKey)", required = true,
                    example = "550e8400-e29b-41d4-a716-446655440000")
            @RequestParam UUID appKey,
            @Valid @RequestBody SendMessageRequest request) {
        TenantEntity tenant = resolveTenant(appKey);
        sendMessageUseCase.execute(tenant, request);
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Historial de mensajes",
            description = "Retorna el historial paginado de mensajes del tenant. Filtrable por dirección y rango de fechas."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Página de mensajes"),
            @ApiResponse(responseCode = "400", description = "Parámetros inválidos",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Tenant no encontrado",
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @GetMapping
    public ResponseEntity<Page<MessageLogResponse>> history(
            @Parameter(description = "appKey del tenant (igual al tenantKey)", required = true,
                    example = "550e8400-e29b-41d4-a716-446655440000")
            @RequestParam UUID appKey,
            @Parameter(description = "Filtrar por dirección: `INBOUND` (recibidos) o `OUTBOUND` (enviados)")
            @RequestParam(required = false) MessageDirection direction,
            @Parameter(description = "Fecha/hora de inicio del rango (ISO-8601, ej: 2026-01-01T00:00:00)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @Parameter(description = "Fecha/hora de fin del rango (ISO-8601, ej: 2026-12-31T23:59:59)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        TenantEntity tenant = resolveTenant(appKey);
        return ResponseEntity.ok(getMessageHistoryUseCase.execute(
                tenant.getTenantKey(), direction, from, to, pageable));
    }

    private TenantEntity resolveTenant(UUID appKey) {
        return tenantService.findByKey(appKey)
                .orElseThrow(() -> new EntityNotFoundException("Tenant no encontrado: " + appKey));
    }
}
