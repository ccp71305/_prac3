package com.inttra.mercury.sso.saml.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cloudsdk.database.annotation.GsiConfig;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.sso.saml.services.metadata.MetadataHelper;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.opensaml.saml2.metadata.EntityDescriptor;
import org.opensaml.xml.io.UnmarshallingException;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnoreNulls;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;

import jakarta.validation.constraints.NotNull;
import java.util.HashSet;
import java.util.List;

/**
 * SAML metadata entity for DynamoDB operations.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * </p>
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@Table(name = "SAMLMetadata")
@DynamoDbBean
public class SAMLMetadata {

    public static final String IDENTITY_PROVIDER_NAME_INDEX = "IDENTITY_PROVIDER_NAME_INDEX";

    @NotNull
    private String entityId;

    @NotNull
    private EntityDescriptorType entityDescriptorType;

    private List<String> referrerHostList;

    private String idpProviderName;

    @NotNull
    private String entityDescriptor;

    private Audit audit;

    private Boolean activeFlag;

    /**
     * Returns the partition key (entity ID).
     *
     * @return the entity ID
     */
    @DynamoDbPartitionKey
    public String getEntityId() {
        return entityId;
    }

    /**
     * GSI partition key for IDENTITY_PROVIDER_NAME_INDEX.
     *
     * @return the IDP provider name
     */
    @GsiConfig(
        indexName = IDENTITY_PROVIDER_NAME_INDEX,
        projection = ProjectionType.ALL
    )
    @DynamoDbSecondaryPartitionKey(indexNames = IDENTITY_PROVIDER_NAME_INDEX)
    public String getIdpProviderName() {
        return idpProviderName;
    }

    /**
     * Entity descriptor with Base64 encoding.
     *
     * @return the entity descriptor
     */
    @DynamoDbConvertedBy(EntityDescriptorConverter.class)
    public String getEntityDescriptor() {
        return entityDescriptor;
    }

    @DynamoDbIgnoreNulls
    public List<String> getReferrerHostList() {
        return referrerHostList;
    }

    @JsonIgnore
    @DynamoDbIgnore
    public EntityDescriptor getEntityDescriptorObject() {
        try {
            return MetadataHelper.unmarshallMetdata(this.entityDescriptor);
        } catch (UnmarshallingException e) {
            throw new RuntimeException(e);
        }
    }

    @JsonIgnore
    @DynamoDbIgnore
    public boolean isActive(){
        return activeFlag == null ? false : activeFlag.booleanValue();
    }

    @JsonIgnore
    @DynamoDbIgnore
    public boolean hasReferrerHostList() {
        return this.referrerHostList != null && !referrerHostList.isEmpty();
    }

    @JsonIgnore
    @DynamoDbIgnore
    public EntityReferrer getEntityReferrer() {
        return EntityReferrer.builder()
                .entityId(entityId)
                .referrerHosts(new HashSet<>(referrerHostList))
                .build();
    }
}
