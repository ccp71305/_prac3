package com.inttra.mercury.sso.saml.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBConvertedBool;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConverted;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashKey;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.saml.services.metadata.MetadataHelper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.xml.io.UnmarshallingException;

import jakarta.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "SAMLMetadata")
public class SAMLMetadata implements DynamoHashKey<String> {

    public static final String IDENTITY_PROVIDER_NAME_INDEX = "IDENTITY_PROVIDER_NAME_INDEX";

    @DynamoDBHashKey(attributeName = "entityId")
    @NotNull
    private String entityId;

    @DynamoDBAttribute
    @DynamoDBTypeConvertedEnum
    @NotNull
    private EntityDescriptorType entityDescriptorType;

    @DynamoDBAttribute
    private List<String> referrerHostList;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = IDENTITY_PROVIDER_NAME_INDEX)
    private String idpProviderName;


    @DynamoDBTypeConverted(converter = EntityDescriptorConverter.class)
    @NotNull
    private String entityDescriptor;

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

    @JsonIgnore
    @DynamoDBIgnore
    public EntityDescriptor getEntityDescriptorObject() {
        try {
            return MetadataHelper.unmarshallMetdata(this.entityDescriptor);
        } catch (UnmarshallingException e) {
            throw new RuntimeException(e);
        }
    }

    @JsonIgnore
    @DynamoDBIgnore
    public boolean isActive(){
        return activeFlag == null ? false : activeFlag.booleanValue();
    }

    @JsonIgnore
    @DynamoDBIgnore
    public boolean hasReferrerHostList() {
        return this.referrerHostList != null && !referrerHostList.isEmpty();
    }

    @JsonIgnore
    @DynamoDBIgnore
    public EntityReferrer getEntityReferrer() {
        return EntityReferrer.builder()
                .entityId(entityId)
                .referrerHosts(new HashSet<>(referrerHostList))
                .build();
    }
}
