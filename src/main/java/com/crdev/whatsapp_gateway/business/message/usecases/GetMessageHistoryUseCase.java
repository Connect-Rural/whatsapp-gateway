package com.crdev.whatsapp_gateway.business.message.usecases;

import com.crdev.whatsapp_gateway.app.message.dto.response.MessageLogResponse;
import com.crdev.whatsapp_gateway.business.message.MessageLogService;
import com.crdev.whatsapp_gateway.business.message.mapper.MessageAppMapper;
import com.crdev.whatsapp_gateway.business.message.specs.MessageLogSpecs;
import com.crdev.whatsapp_gateway.data.message.MessageDirection;
import com.crdev.whatsapp_gateway.data.message.MessageLogEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class GetMessageHistoryUseCase {

    private final MessageLogService messageLogService;
    private final MessageAppMapper mapper;

    public Page<MessageLogResponse> execute(UUID tenantKey, MessageDirection direction,
                                             LocalDateTime from, LocalDateTime to,
                                             Pageable pageable) {
        Specification<MessageLogEntity> spec = MessageLogSpecs.hasTenant(tenantKey);

        if (direction != null) spec = spec.and(MessageLogSpecs.hasDirection(direction));
        if (from != null) spec = spec.and(MessageLogSpecs.createdAfter(from));
        if (to != null) spec = spec.and(MessageLogSpecs.createdBefore(to));

        return messageLogService.findFiltered(spec, pageable).map(mapper::toResponse);
    }
}
