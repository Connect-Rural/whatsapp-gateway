package com.crdev.whatsapp_gateway.data.automation;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "workflows", schema = "whatsapp_gateway")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WorkflowEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "workflow_key")
    private UUID workflowKey;

    @Column(name = "tenant_key", nullable = false)
    private UUID tenantKey;

    @Column(nullable = false)
    private String name;

    @Builder.Default
    private boolean active = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
