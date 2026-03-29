package com.crdev.whatsapp_gateway.business.queue;

import com.crdev.whatsapp_gateway.business.automation.usecases.ProcessIncomingMessageUseCase;
import com.crdev.whatsapp_gateway.business.queue.dto.GatewayEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WhatsappEventConsumer {

    private final CallbackForwarderService forwarderService;
    private final ProcessIncomingMessageUseCase processIncomingMessageUseCase;

    @RabbitListener(queues = "${rabbitmq.queue.forward}")
    public void consume(GatewayEventDto event) {
        log.info("[Consumer] Evento recibido - tenant: {}, tipo: {}", event.getTenantKey(), event.getEvent());

        // Run automation workflows before forwarding to callback
        processIncomingMessageUseCase.execute(event);

        if (event.getCallbackUrl() == null || event.getCallbackUrl().isBlank()) {
            log.warn("[Consumer] Tenant {} no tiene callbackUrl configurado, evento descartado", event.getTenantKey());
            return;
        }

        forwarderService.forward(event.getCallbackUrl(), event);
    }
}
