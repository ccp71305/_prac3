package com.inttra.mercury.sso.oauth.model;

import com.amazonaws.services.dynamodbv2.datamodeling.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.sso.common.model.Audit;
import com.inttra.mercury.validator.EnumValidator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minidev.json.JSONObject;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDBTable(tableName = "OAuthMetadata")
public class OAuthMetadata implements DynamoHashAndSortKey<String, String> {

    public static final String AUTHENTICATION_PROVIDER_NAME_INDEX = "AUTHENTICATION_PROVIDER_NAME_INDEX";

    @DynamoDBHashKey(attributeName = "id")
    @NotBlank
    private String id;

    @DynamoDBAttribute
    private List<String> referrerHostList;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = AUTHENTICATION_PROVIDER_NAME_INDEX)
    private String authenticationProviderName;

    @NotNull
    @DynamoDBRangeKey(attributeName = "metadataType")
    @DynamoDBAttribute
    @EnumValidator(enumType = OAuthMetadataType.class, message = "Invalid OAuthMetadataType")
    private String metadataType;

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

    @DynamoDBIgnore
    public static OAuthMetadataBuilder builder() {
        return new OAuthMetadataBuilder();
    }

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
        return this.metadataType;
    }

    @Override
    public void setSortKey(String sortKey) {
        this.setMetadataType(sortKey);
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
