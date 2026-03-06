package com.crdev.whatsapp_gateway.business.tenant.mapper;

import com.crdev.whatsapp_gateway.app.tenant.dto.response.TenantResponse;
import com.crdev.whatsapp_gateway.data.tenant.TenantEntity;
import org.springframework.stereotype.Component;

@Component
public class TenantAppMapper {

    public TenantResponse toResponse(TenantEntity entity) {
        return TenantResponse.builder()
                .tenantKey(entity.getTenantKey())
                .name(entity.getName())
                .appKey(entity.getTenantKey())
                .phoneNumberId(entity.getPhoneNumberId())
                .callbackUrl(entity.getCallbackUrl())
                .allowedMessageTypes(entity.getAllowedMessageTypes())
                .active(entity.isActive())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
