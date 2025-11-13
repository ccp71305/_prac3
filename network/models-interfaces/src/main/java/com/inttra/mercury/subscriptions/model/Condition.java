package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;

import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * Condition for subscription filtering.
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
public class Condition {

    @NotNull
    private TargetType targetType;

    @NotNull
    private Operator operator;

    @NotNull
    private ValueType valueType;

    @NotBlank
    private List<String> values;

}
