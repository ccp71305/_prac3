package com.inttra.mercury.registration.model;

import com.inttra.mercury.cloudsdk.database.api.id.EntityId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Entity ID implementation for Registration entities.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationEntityId implements EntityId {
    
    private String registrationId;

    @Override
    public boolean isValid() {
        return registrationId != null && !registrationId.trim().isEmpty();
    }

    public static RegistrationEntityId of(String registrationId) {
        final RegistrationEntityId entityId = new RegistrationEntityId();
        entityId.registrationId = registrationId;
        return entityId;
    }
    
    /**
     * Called from AbstractDynamoRepository#extractPartitionKeyValue() to extract the partition key value.
     * @return registrationId
     */
    public String getPartitionKey() {
        return this.registrationId;
    }
}