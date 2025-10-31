package com.inttra.mercury.auth.config;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * POJO for YAML binding of DynamoDB configuration.
 * This class is used for binding configuration from YAML and then mapping to DynamoDbClientConfig.
 *
 * <p>Example YAML configuration:
 * <pre>
 * dynamoDbConfig:
 *   environment: "dev"
 *   readCapacityUnits: 5
 *   writeCapacityUnits: 5
 *   region: "us-west-2"                    # Optional: defaults to us-east-1
 *   endpointOverride: "http://localhost:8000"  # Optional: for local DynamoDB
 * </pre>
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AuthDynamoConfig {
    /**
     * Environment name used as a table prefix (e.g., "inttra_dev", "inttra2_prod").
     */
    @NotBlank
    private String environment;
    
    /**
     * Read capacity units for DynamoDB tables.
     */
    @NotNull
    @Min(1)
    private Long readCapacityUnits;
    
    /**
     * Write capacity units for DynamoDB tables.
     */
    @NotNull
    @Min(1)
    private Long writeCapacityUnits;
    
    /**
     * AWS region for DynamoDB.
     * Example values: "us-east-1", "us-west-2", "eu-west-1"
     * This is used as fallback if AWS region cannot be determined from environment.
     */
    @NotBlank
    private String region;
    
    /**
     * Custom endpoint override for DynamoDB.
     * Optional: Used for local development (e.g., DynamoDB Local).
     * Example: "http://localhost:8000"
     */
    private String endpointOverride;
    
    private boolean sseEnabled;
}
