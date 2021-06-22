package com.inttra.mercury.sso.oauth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBConvertedBool;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.sso.common.model.Audit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.JSONObject;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "OAuthMetadata")
public class OAuthMetadata implements DynamoHashAndSortKey<String, String> {

    @DynamoDBHashKey(attributeName = "id")
    @NotBlank
    private String id;

    @DynamoDBAttribute
    private List<String> referrerHostList;

    @DynamoDBTypeConvertedEnum
    @NotNull
    @DynamoDBRangeKey(attributeName = "metadataType")
    private OAuthMetadataType metadataType;

    @DynamoDBConvertedBool(DynamoDBConvertedBool.Format.true_false)
    private Boolean isDynamic;

    @DynamoDBTypeConverted(converter = OIDCMetadataConverter.class)
    private JSONObject oidcMetadata;

    @DynamoDBAttribute
    private OAuthClientInfo clientInfo;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBConvertedBool(DynamoDBConvertedBool.Format.true_false)
    private Boolean activeFlag;

    @Override
    public String getHashKey() {
        return id;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.id = hashKey;
    }

    @Override
    public String getSortKey() {
        return this.metadataType.name();
    }

    @Override
    public void setSortKey(String sortKey) {
        this.setMetadataType(OAuthMetadataType.valueOf(sortKey.trim().toUpperCase()));
    }
}
