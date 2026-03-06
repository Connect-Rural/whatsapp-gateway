package com.crdev.whatsapp_gateway.app.message.dto.request;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class SendMessageValidator implements ConstraintValidator<ValidSendMessage, SendMessageRequest> {

    @Override
    public boolean isValid(SendMessageRequest req, ConstraintValidatorContext ctx) {
        if (req.getType() == null) return true; // @NotNull on type handles this

        ctx.disableDefaultConstraintViolation();
        boolean valid = true;

        switch (req.getType()) {
            case TEXT -> {
                if (isBlank(req.getText())) {
                    addViolation(ctx, "text", "Requerido para tipo TEXT");
                    valid = false;
                }
            }
            case IMAGE, VIDEO, DOCUMENT, AUDIO -> {
                if (isBlank(req.getMediaUrl())) {
                    addViolation(ctx, "mediaUrl", "Requerido para tipo " + req.getType());
                    valid = false;
                }
            }
            case TEMPLATE -> {
                if (isBlank(req.getTemplateName())) {
                    addViolation(ctx, "templateName", "Requerido para tipo TEMPLATE");
                    valid = false;
                }
                if (isBlank(req.getLanguageCode())) {
                    addViolation(ctx, "languageCode", "Requerido para tipo TEMPLATE");
                    valid = false;
                }
            }
            case INTERACTIVE -> {
                if (req.getInteractive() == null || req.getInteractive().isEmpty()) {
                    addViolation(ctx, "interactive", "Requerido para tipo INTERACTIVE");
                    valid = false;
                }
            }
            case REACTION -> {
                if (isBlank(req.getReactionMessageId())) {
                    addViolation(ctx, "reactionMessageId", "Requerido para tipo REACTION");
                    valid = false;
                }
                if (isBlank(req.getEmoji())) {
                    addViolation(ctx, "emoji", "Requerido para tipo REACTION");
                    valid = false;
                }
            }
        }

        return valid;
    }

    private void addViolation(ConstraintValidatorContext ctx, String field, String message) {
        ctx.buildConstraintViolationWithTemplate(message)
                .addPropertyNode(field)
                .addConstraintViolation();
    }

    private boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
