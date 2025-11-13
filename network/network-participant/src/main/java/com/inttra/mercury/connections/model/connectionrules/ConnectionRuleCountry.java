package com.inttra.mercury.connections.model.connectionrules;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.connections.model.FieldIdentifier;
import com.inttra.mercury.geography.model.CountryBasics;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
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
    @DynamoDbIgnore
    public String toString() {
        return String.format("Id: %s, Name: %s, Code: %s", id, name, code);
    }

    @Override
    @JsonIgnore
    @DynamoDbIgnore
    public String getFieldName() {
        return "connectionRuleCountry";
    }

    @Override
    @JsonIgnore
    @DynamoDbIgnore
    public String getDisplayName() {
        return "Connection Rule Country";
    }

    @Override
    @JsonIgnore
    @DynamoDbIgnore
    public boolean hasSameIdentifier(ConnectionRuleCountry fieldToCompare) {
        return fieldToCompare == null ? false :
                this.id == fieldToCompare.id;
    }

    @JsonIgnore
    public CountryBasics getCountryBasics(boolean selected) {
        return CountryBasics.builder()
                .id(this.id)
                .name(this.name)
                .isoAlpha2Code(this.code)
                .selected(selected)
                .build();
    }
}
