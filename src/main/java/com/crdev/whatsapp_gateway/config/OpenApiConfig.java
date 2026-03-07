package com.crdev.whatsapp_gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("WhatsApp Gateway API")
                        .description("""
                                Microservicio gateway multi-tenant para WhatsApp Business API.

                                Permite a múltiples tenants enviar y recibir mensajes de WhatsApp a través \
                                de un único endpoint de webhook registrado en Meta.

                                **Flujo de mensajes entrantes**: Meta → Webhook → RabbitMQ → callback_url del tenant.

                                **Flujo de mensajes salientes**: Tenant → `/api/messages/send` → Meta API.
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("CRDevelopment")
                                .email("dev@crdev.com")))
                .servers(List.of(
                        new Server().url("http://localhost:8081").description("Local")
                ));
    }
}
