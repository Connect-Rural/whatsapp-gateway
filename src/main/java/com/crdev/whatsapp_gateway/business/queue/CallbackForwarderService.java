package com.crdev.whatsapp_gateway.business.queue;

import com.crdev.whatsapp_gateway.business.queue.dto.GatewayEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Recover;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

@Slf4j
@Service
@RequiredArgsConstructor
public class CallbackForwarderService {

    private final RestClient.Builder restClientBuilder;

    @Retryable(
            retryFor = Exception.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 2000, multiplier = 2)
    )
    public void forward(String callbackUrl, GatewayEventDto event) {
        restClientBuilder.build()
                .post()
                .uri(callbackUrl)
                .body(event)
                .retrieve()
                .toBodilessEntity();

        log.info("[Forwarder] Evento enviado a {} - tenant: {}", callbackUrl, event.getTenantKey());
    }

    @Recover
    public void recover(Exception e, String callbackUrl, GatewayEventDto event) {
        log.error("[Forwarder] Fallaron todos los reintentos para {} - tenant: {} - error: {}",
                callbackUrl, event.getTenantKey(), e.getMessage());
    }
}
