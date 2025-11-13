package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import jakarta.validation.constraints.NotNull;

/**
 * Additional parameters needed for an action will be a part of Action Parameters.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * </p>
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
@DynamoDbBean
public class ActionParameter {

    @NotNull
    private ActionParameterType actionParameterType;

    @NotNull
    private String name;

    @NotNull
    private String value;
}
