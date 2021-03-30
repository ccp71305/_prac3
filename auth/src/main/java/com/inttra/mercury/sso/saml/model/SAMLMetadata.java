package com.inttra.mercury.sso.saml.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBConvertedBool;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.opensaml.saml2.metadata.EntityDescriptor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "SAMLMetadata")
public class SAMLMetadata implements DynamoHashKey<String> {

    @DynamoDBHashKey(attributeName = "entityId")
    private String entityId;

    @DynamoDBAttribute
    @DynamoDBTypeConvertedEnum
    private EntityType entityType;

    @DynamoDBTypeConverted(converter = EntityDescriptorConverter.class)
    private EntityDescriptor entityDescriptor;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBConvertedBool(DynamoDBConvertedBool.Format.true_false)
    private Boolean activeFlag;

    @Override
    public String getHashKey() {
        return entityId;
    }

    @Override
    public void setHashKey(String hashKey) {
        this.entityId = hashKey;
    }
}
