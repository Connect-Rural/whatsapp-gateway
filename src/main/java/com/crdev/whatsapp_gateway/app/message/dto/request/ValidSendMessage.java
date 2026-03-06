package com.crdev.whatsapp_gateway.app.message.dto.request;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = SendMessageValidator.class)
public @interface ValidSendMessage {
    String message() default "Campos requeridos faltantes para el tipo de mensaje indicado";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
