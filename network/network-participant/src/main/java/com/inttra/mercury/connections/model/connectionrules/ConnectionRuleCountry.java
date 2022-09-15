package com.inttra.mercury.connections.model.connectionrules;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.connections.model.FieldIdentifier;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class ConnectionRuleCountry extends FieldIdentifier<ConnectionRuleCountry> {

    @Positive
    private int id;

    @NotBlank
    private String name;

    @Length(min = 2, max = 2)
    @NotBlank
    private String code;


    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String toString() {
        return String.format("Id: %s, Name: %s, Code: %s", id, name, code);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getFieldName() {
        return "connectionRuleCountry";
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getDisplayName() {
        return "Connection Rule Country";
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public boolean hasSameIdentifier(ConnectionRuleCountry fieldToCompare) {
        return fieldToCompare == null ? false :
                this.id == fieldToCompare.id;
    }
}
