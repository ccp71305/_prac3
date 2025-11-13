package com.inttra.mercury.connections.persistence.model.mercury;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import jakarta.validation.constraints.NotBlank;

/**
 * Field nested object for ConnectionsAuditTrail.
 * Migrated to AWS SDK 2.x Enhanced Client.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDbBean
public class Field {

    @NotBlank
    private String name;

    @NotBlank
    private String displayName;

    private String oldValue;

    private String newValue;
}
