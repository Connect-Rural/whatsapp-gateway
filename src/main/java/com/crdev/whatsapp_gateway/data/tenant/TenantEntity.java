package com.crdev.whatsapp_gateway.data.tenant;

import com.crdev.whatsapp_gateway.data.message.MessageType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tenants", schema = "whatsapp_gateway")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TenantEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "tenant_key")
    private UUID tenantKey;

    @Column(nullable = false)
    private String name;

    @Column(name = "phone_number_id", nullable = false)
    private String phoneNumberId;

    @Column(name = "access_token", nullable = false)
    private String accessToken;

    @Column(name = "callback_url", nullable = false)
    private String callbackUrl;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "tenant_allowed_message_types",
            schema = "whatsapp_gateway",
            joinColumns = @JoinColumn(name = "tenant_key")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "message_type")
    private List<MessageType> allowedMessageTypes;

    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
