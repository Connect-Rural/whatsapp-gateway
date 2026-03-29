package com.crdev.whatsapp_gateway.data.automation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EdgeRepository extends JpaRepository<EdgeEntity, UUID> {

    List<EdgeEntity> findBySourceNodeKey(UUID sourceNodeKey);

    Optional<EdgeEntity> findBySourceNodeKeyAndConditionValue(UUID sourceNodeKey, Boolean conditionValue);
}
