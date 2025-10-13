package com.inttra.mercury.registration.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * POJO for YAML binding of DynamoDB configuration.
 * This class is used for binding configuration from YAML and then mapping to DynamoDbClientConfig.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RegistrationDynamoConfig {

    @NotBlank
    private String environment;

    @NotNull
    @Min(1)
    private Long readCapacityUnits;

    @NotNull
    @Min(1)
    private Long writeCapacityUnits;
}