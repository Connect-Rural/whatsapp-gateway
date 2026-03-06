package com.crdev.whatsapp_gateway.business.message.specs;

import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.message.MessageLogEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.UUID;

public class MessageLogSpecs {

    private MessageLogSpecs() {}

    public static Specification<MessageLogEntity> hasTenant(UUID tenantKey) {
        return (root, query, cb) -> cb.equal(root.get("tenantKey"), tenantKey);
    }

    public static Specification<MessageLogEntity> hasDirection(MessageDirection direction) {
        return (root, query, cb) -> cb.equal(root.get("direction"), direction);
    }

    public static Specification<MessageLogEntity> createdAfter(LocalDateTime from) {
        return (root, query, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), from);
    }

    public static Specification<MessageLogEntity> createdBefore(LocalDateTime to) {
        return (root, query, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), to);
    }
}
