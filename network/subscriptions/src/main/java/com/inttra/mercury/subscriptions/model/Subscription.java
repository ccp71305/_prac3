package com.inttra.mercury.subscriptions.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.NotEmpty;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static java.util.stream.Collectors.joining;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "subscriptions")
public class Subscription implements DynamoHashKey<String> {
    
    public static final String SUBSCRIPTION_MODULE_INDEX = "module_index";

    @NotNull
    @DynamoDBAttribute
    private Integer inttraCompanyId; // part of hashKey

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    @DynamoDBIndexHashKey(globalSecondaryIndexName = SUBSCRIPTION_MODULE_INDEX)
    private ModuleType moduleType; // part of hashKey

    @NotNull
    @DynamoDBTypeConvertedEnum
    @DynamoDBAttribute
    private ContextCode contextCode; // part of hashKey

    @Valid
    @DynamoDBAttribute(attributeName = "conditions")
    private List<Condition> conditions;

    @Valid
    @NotEmpty
    @DynamoDBAttribute(attributeName = "actions")
    private List<Action> actions;
    
    @Valid
    @DynamoDBAttribute
    private Map<String, String> preferences;

    @JsonIgnore
    @DynamoDBHashKey(attributeName = "hashKey")
    @Override
    public String getHashKey() {
        return Stream.of(inttraCompanyId, moduleType, contextCode)
            .map(s -> s == null ? "" : s.toString())
            .collect(joining(KEY_SPLITTER));
    }

    @Override
    public void setHashKey(String hashKey) {
        final String[] keys = hashKey.split("\\" + KEY_SPLITTER);
        this.setInttraCompanyId(Integer.valueOf(keys[0]));
        this.setModuleType(ModuleType.valueOf(keys[1]));
        this.setContextCode(ContextCode.valueOf(keys[2]));
    }

}
