package com.inttra.mercury.sso.oauth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cloudsdk.database.annotation.GsiConfig;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.validator.EnumValidator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.JSONObject;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnoreNulls;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

/**
 * OAuth metadata entity for DynamoDB operations.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * Composite key: id (partition key) + metadataType (sort key).
 * </p>
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@Table(name = "OAuthMetadata")
@DynamoDbBean
public class OAuthMetadata {

    public static final String AUTHENTICATION_PROVIDER_NAME_INDEX = "AUTHENTICATION_PROVIDER_NAME_INDEX";

    @NotBlank
    private String id;

    private List<String> referrerHostList;

    private String authenticationProviderName;

    @NotNull
    @EnumValidator(enumType = OAuthMetadataType.class, message = "Invalid OAuthMetadataType")
    private String metadataType;

    private Boolean isDynamic;

    private JSONObject oidcMetadata;

    private OAuthClientInfo clientInfo;

    private Audit audit;

    private Boolean activeFlag;

    /**
     * Returns the partition key (ID).
     *
     * @return the ID
     */
    @DynamoDbPartitionKey
    public String getId() {
        return id;
    }

    /**
     * Returns the sort key (metadata type).
     *
     * @return the metadata type
     */
    @DynamoDbSortKey
    public String getMetadataType() {
        return metadataType;
    }

    /**
     * GSI partition key for AUTHENTICATION_PROVIDER_NAME_INDEX.
     *
     * @return the authentication provider name
     */
    @GsiConfig(
        indexName = AUTHENTICATION_PROVIDER_NAME_INDEX,
        projection = ProjectionType.KEYS_ONLY
    )
    @DynamoDbSecondaryPartitionKey(indexNames = AUTHENTICATION_PROVIDER_NAME_INDEX)
    public String getAuthenticationProviderName() {
        return authenticationProviderName;
    }

    /**
     * OIDC metadata as JSON object.
     *
     * @return the OIDC metadata
     */
    @DynamoDbConvertedBy(OIDCMetadataConverter.class)
    public JSONObject getOidcMetadata() {
        return oidcMetadata;
    }

    /**
     * Returns the referrer host list.
     *
     * @return the referrer host list
     */
    @DynamoDbIgnoreNulls
    public List<String> getReferrerHostList() {
        return referrerHostList;
    }

    @DynamoDbIgnore
    public static OAuthMetadataBuilder builder() {
        return new OAuthMetadataBuilder();
    }

    public static class OAuthMetadataBuilder {
        private @NotBlank String id;
        private List<String> referrerHostList;
        private @NotNull String metadataType;
        private Boolean isDynamic;
        private JSONObject oidcMetadata;
        private OAuthClientInfo clientInfo;
        private Audit audit;
        private Boolean activeFlag;
        private String authenticationProviderName;

        OAuthMetadataBuilder() {
        }

        public OAuthMetadataBuilder id(@NotBlank String id) {
            this.id = id;
            return this;
        }

        public OAuthMetadataBuilder referrerHostList(List<String> referrerHostList) {
            this.referrerHostList = referrerHostList;
            return this;
        }

        public OAuthMetadataBuilder metadataType(@NotNull String metadataType) {
            this.metadataType = OAuthMetadataType.valueOf(metadataType).name();
            return this;
        }

        public OAuthMetadataBuilder metadataType(@NotNull OAuthMetadataType metadataType) {
            this.metadataType = metadataType.name();
            return this;
        }

        public OAuthMetadataBuilder isDynamic(Boolean isDynamic) {
            this.isDynamic = isDynamic;
            return this;
        }

        public OAuthMetadataBuilder oidcMetadata(JSONObject oidcMetadata) {
            this.oidcMetadata = oidcMetadata;
            return this;
        }

        public OAuthMetadataBuilder clientInfo(OAuthClientInfo clientInfo) {
            this.clientInfo = clientInfo;
            return this;
        }

        public OAuthMetadataBuilder audit(Audit audit) {
            this.audit = audit;
            return this;
        }

        public OAuthMetadataBuilder activeFlag(Boolean activeFlag) {
            this.activeFlag = activeFlag;
            return this;
        }

        public OAuthMetadataBuilder authenticationProviderName(String authenticationProviderName) {
            this.authenticationProviderName = authenticationProviderName;
            return this;
        }

        public OAuthMetadata build() {
            return new OAuthMetadata(id,
                    referrerHostList,
                    authenticationProviderName,
                    metadataType,
                    isDynamic,
                    oidcMetadata,
                    clientInfo,
                    audit,
                    activeFlag);
        }

        public String toString() {
            return "OAuthMetadata.OAuthMetadataBuilder(id=" + this.id + ", referrerHostList=" + this.referrerHostList + ", authenticationProviderName=" + this.authenticationProviderName + ", metadataType=" + this.metadataType + ", isDynamic=" + this.isDynamic + ", oidcMetadata=" + this.oidcMetadata + ", clientInfo=" + this.clientInfo + ", audit=" + this.audit + ", activeFlag=" + this.activeFlag + ")";
        }
    }
}
