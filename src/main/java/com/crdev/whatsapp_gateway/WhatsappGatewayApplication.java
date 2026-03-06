package com.crdev.whatsapp_gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.retry.annotation.EnableRetry;

@SpringBootApplication
@EnableRetry
public class WhatsappGatewayApplication {
    public static void main(String[] args) {
        SpringApplication.run(WhatsappGatewayApplication.class, args);
    }
}
