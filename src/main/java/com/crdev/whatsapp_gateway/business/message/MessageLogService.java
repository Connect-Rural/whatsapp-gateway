package com.crdev.whatsapp_gateway.business.message;

import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.message.MessageLogEntity;
import com.crdev.whatsapp_gateway.data.message.MessageLogRepository;
import com.crdev.whatsapp_gateway.data.message.MessageStatus;
import com.crdev.whatsapp_gateway.data.message.MessageType;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MessageLogService {

    private final MessageLogRepository messageLogRepository;

    public MessageLogEntity save(UUID tenantKey, MessageDirection direction,
                                  String fromNumber, String toNumber,
                                  MessageType type, String content,
                                  String waMessageId, MessageStatus status) {
        MessageLogEntity log = MessageLogEntity.builder()
                .tenantKey(tenantKey)
                .direction(direction)
                .fromNumber(fromNumber)
                .toNumber(toNumber)
                .messageType(type)
                .content(content)
                .waMessageId(waMessageId)
                .status(status)
                .createdAt(LocalDateTime.now())
                .build();
        return messageLogRepository.save(log);
    }

    public boolean existsByWaMessageId(String waMessageId) {
        return messageLogRepository.existsByWaMessageId(waMessageId);
    }

    public Page<MessageLogEntity> findByTenant(UUID tenantKey, Pageable pageable) {
        return messageLogRepository.findByTenantKeyOrderByCreatedAtDesc(tenantKey, pageable);
    }

    public Page<MessageLogEntity> findFiltered(Specification<MessageLogEntity> spec, Pageable pageable) {
        return messageLogRepository.findAll(spec, pageable);
    }
}
