package com.crdev.whatsapp_gateway.business.automation.usecases;

import com.crdev.whatsapp_gateway.data.automation.WorkflowRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Component
@RequiredArgsConstructor
public class DeleteWorkflowUseCase {

    private final WorkflowRepository workflowRepository;

    @Transactional
    public void execute(UUID workflowKey) {
        if (!workflowRepository.existsById(workflowKey)) {
            throw new EntityNotFoundException("Workflow no encontrado: " + workflowKey);
        }
        // ON DELETE CASCADE en DB elimina nodos y aristas automáticamente
        workflowRepository.deleteById(workflowKey);
    }
}
