package com.inttra.mercury.optionalvalidations.model;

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
 * Condition for optional validation rules.
 * Uses AWS SDK 2.x Enhanced Client annotations.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDbBean
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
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
