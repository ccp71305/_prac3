package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;

import jakarta.validation.constraints.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Action for subscription processing.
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
public class Action {

    @NotNull
    private ActionType actionType;

    @NotBlank
    private String refId;

    private String ediId;

    private String envelope;

    private List<ActionParameter> actionParameters;

    private Boolean secure;

    @DynamoDbIgnore
    @JsonIgnore
    public List<String> getHeaders() {
        if (null != actionParameters ) {
            return actionParameters.stream()
                    .filter(item -> item.getActionParameterType().equals(ActionParameterType.HEADER))
                    .map(item -> item.getName())
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<String> getParameters() {
        if (null != actionParameters ) {
            return actionParameters.stream()
                    .filter(item -> item.getActionParameterType().equals(ActionParameterType.PARAMETER))
                    .map(item -> item.getName())
                    .collect(Collectors.toList());
        }

        return Collections.emptyList();
    }

}
