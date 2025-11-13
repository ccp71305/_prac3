package com.inttra.mercury.subscriptions.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Customization configuration for subscription.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDbBean
public class Customization {

    @NotNull
    boolean enabled;

    @NotNull
    String name;
    
    List<String> carrierSCACs;
}
