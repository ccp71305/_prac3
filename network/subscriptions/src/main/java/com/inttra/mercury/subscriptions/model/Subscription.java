package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "subscriptions")
public class Subscription implements DynamoHashKey<String> {

    @NotNull
    @DynamoDBAttribute
    private Integer inttraCompnayId; // part of hashKey

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private ModuleType moduleType; // part of hashKey

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private ContextCode contextCode; // part of hashKey

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "conditions")
    private List<Condition> conditions;

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "actions")
    private List<Action> actions;

    @JsonIgnore
    @DynamoDBHashKey(attributeName = "hashKey")
    @Override
    public String getHashKey() {
        return Stream.of(inttraCompnayId, moduleType, contextCode)
            .map(s -> s == null ? "" : s.toString())
            .collect(joining(KEY_SPLITTER));
    }

    @Override
    public void setHashKey(String hashKey) {
        final String[] keys = hashKey.split("\\" + KEY_SPLITTER);
        this.setInttraCompnayId(Integer.valueOf(keys[0]));
        this.setModuleType(ModuleType.valueOf(keys[1]));
        this.setContextCode(ContextCode.valueOf(keys[2]));
    }

}
