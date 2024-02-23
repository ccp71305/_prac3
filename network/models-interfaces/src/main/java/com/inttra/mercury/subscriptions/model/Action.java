package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBConvertedBool;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import jakarta.validation.constraints.NotNull;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
@Builder
public class Action {

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private ActionType actionType;

    @NotEmpty
    @DynamoDBAttribute
    private String refId;

    @DynamoDBAttribute
    private String ediId;

    @DynamoDBAttribute
    private String envelope;

    @DynamoDBAttribute
    private List<ActionParameter> actionParameters;

    @DynamoDBConvertedBool(DynamoDBConvertedBool.Format.true_false)
    private Boolean secure;


    @DynamoDBIgnore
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

    @DynamoDBIgnore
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
