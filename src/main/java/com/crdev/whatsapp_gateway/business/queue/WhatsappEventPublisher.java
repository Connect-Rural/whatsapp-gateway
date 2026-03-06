package com.crdev.whatsapp_gateway.business.queue;

import com.crdev.whatsapp_gateway.business.queue.dto.GatewayEventDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class WhatsappEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.events}")
    private String exchange;

    @Value("${rabbitmq.routing-key.events}")
    private String routingKey;

    public void publish(GatewayEventDto event) {
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, event);
            log.info("[Queue] Evento publicado - tenant: {}, tipo: {}", event.getTenantKey(), event.getEvent());
        } catch (Exception e) {
            log.error("[Queue] Error al publicar evento para tenant {}: {}", event.getTenantKey(), e.getMessage());
        }
    }
}
