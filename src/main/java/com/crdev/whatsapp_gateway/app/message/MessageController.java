package com.crdev.whatsapp_gateway.app.message;

import com.crdev.whatsapp_gateway.app.message.dto.request.SendMessageRequest;
import com.crdev.whatsapp_gateway.app.message.dto.response.MessageLogResponse;
import com.crdev.whatsapp_gateway.business.message.usecases.GetMessageHistoryUseCase;
import com.crdev.whatsapp_gateway.business.message.usecases.SendMessageUseCase;
import com.crdev.whatsapp_gateway.business.tenant.TenantService;
import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/messages")
@RequiredArgsConstructor
public class MessageController {

    private final SendMessageUseCase sendMessageUseCase;
    private final GetMessageHistoryUseCase getMessageHistoryUseCase;
    private final TenantService tenantService;

    @PostMapping("/send")
    public ResponseEntity<Void> send(
            @RequestParam UUID appKey,
            @Valid @RequestBody SendMessageRequest request) {
        TenantEntity tenant = resolveTenant(appKey);
        sendMessageUseCase.execute(tenant, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public ResponseEntity<Page<MessageLogResponse>> history(
            @RequestParam UUID appKey,
            @RequestParam(required = false) MessageDirection direction,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime to,
            Pageable pageable) {
        TenantEntity tenant = resolveTenant(appKey);
        return ResponseEntity.ok(getMessageHistoryUseCase.execute(
                tenant.getTenantKey(), direction, from, to, pageable));
    }

    private TenantEntity resolveTenant(UUID appKey) {
        return tenantService.findByKey(appKey)
                .orElseThrow(() -> new EntityNotFoundException("Tenant no encontrado: " + appKey));
    }
}
