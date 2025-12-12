package com.inttra.mercury.subscriptions.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.cloudsdk.database.annotation.GsiConfig;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Subscription entity for DynamoDB operations.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@Table(name = "subscriptions")
@DynamoDbBean
public class Subscription {

    public static final String SUBSCRIPTION_MODULE_INDEX = "module_index";

    public static final String SUBSCRIPTION_MODULE_COMPANY_ID_INDEX = "inttra_company_id_module_index";
    public static final String SUBSCRIPTION_MODULE_EDI_ID_INDEX = "edi_id_module_index";
    public static final String SUBSCRIPTION_MODULE_FTP_ID_INDEX = "ftp_id_module_index";

    public static final String SUBSCRIPTION_IDENTIFIER_COMPANY = "company";

    public static final String SUBSCRIPTION_SORT_BY_NAME = "name";
    public static final String SUBSCRIPTION_SORT_BY_COMPANY_ID = "inttraCompanyId";
    public static final String SUBSCRIPTION_SORT_BY_MODULETYPE = "moduleType";
    public static final String SUBSCRIPTION_SORT_BY_EDI_ID = "ediId";
    public static final String SUBSCRIPTION_SORT_BY_FTP_ID = "ftpId";

    /**
     * Primary key - auto-generated subscription ID
     */
    @lombok.Getter(lombok.AccessLevel.NONE)
    private String hashKey;

    @Valid
    @lombok.Getter(lombok.AccessLevel.NONE)
    private Integer inttraCompanyId;

    @Valid
    @lombok.Getter(lombok.AccessLevel.NONE)
    private String ediId;

    @Valid
    @lombok.Getter(lombok.AccessLevel.NONE)
    private String ftpId;

    @Valid
    @NotNull
    private ModuleType moduleType;

    @Valid
    private String name;

    @Valid
    private String groupName;

    @Valid
    private Integer priority;

    private ContextCode contextCode;

    @Valid
    private List<Condition> conditions;

    private ConditionOperator conditionOperator;

    @Valid
    @NotEmpty
    @NotNull
    private List<Action> actions;

    @Valid
    private Map<String, String> preferences;

    private Audit audit;

    @Valid
    private Boolean activeFlag;

    @Valid
    private List<Customization> customizations;

    private Map<String, String> readOnlyConfigurations;

    private List<String> ediIdDescription;

    private List<String> aperakEdiIdDescription;

    /**
     * Returns the partition key (subscription hash).
     *
     * @return the hash key
     */
    @DynamoDbPartitionKey
    @DynamoDbAttribute("hashKey")
    public String getHashKey() {
        return hashKey;
    }

    public void setHashKey(final String hashKey) {
        this.hashKey = hashKey;
    }

    /**
     * GSI partition key for inttra_company_id_module_index.
     *
     * @return the company ID
     */
    @GsiConfig(
        indexName = SUBSCRIPTION_MODULE_COMPANY_ID_INDEX,
        projection = ProjectionType.KEYS_ONLY
    )
    @DynamoDbSecondaryPartitionKey(indexNames = {SUBSCRIPTION_MODULE_COMPANY_ID_INDEX})
    public Integer getInttraCompanyId() {
        return inttraCompanyId;
    }

    /**
     * GSI partition key for edi_id_module_index.
     *
     * @return the EDI ID
     */
    @GsiConfig(
        indexName = SUBSCRIPTION_MODULE_EDI_ID_INDEX,
        projection = ProjectionType.KEYS_ONLY
    )
    @DynamoDbSecondaryPartitionKey(indexNames = {SUBSCRIPTION_MODULE_EDI_ID_INDEX})
    public String getEdiId() {
        return ediId;
    }

    /**
     * GSI partition key for ftp_id_module_index.
     *
     * @return the FTP ID
     */
    @GsiConfig(
        indexName = SUBSCRIPTION_MODULE_FTP_ID_INDEX,
        projection = ProjectionType.KEYS_ONLY
    )
    @DynamoDbSecondaryPartitionKey(indexNames = {SUBSCRIPTION_MODULE_FTP_ID_INDEX})
    public String getFtpId() {
        return ftpId;
    }

    /**
     * GSI partition key for module_index and sort key for other GSIs.
     *
     * @return the module type
     */
    @GsiConfig(
        indexName = SUBSCRIPTION_MODULE_INDEX,
        projection = ProjectionType.KEYS_ONLY
    )
    @DynamoDbSecondaryPartitionKey(indexNames = {SUBSCRIPTION_MODULE_INDEX})
    @DynamoDbSecondarySortKey(indexNames = {
        SUBSCRIPTION_MODULE_COMPANY_ID_INDEX,
        SUBSCRIPTION_MODULE_EDI_ID_INDEX,
        SUBSCRIPTION_MODULE_FTP_ID_INDEX
    })
    public ModuleType getModuleType() {
        return moduleType;
    }

    public Boolean getActiveFlag() {
        return activeFlag == null ? true : activeFlag;
    }


    public Integer getPriority() {
        return priority == null ? 9999 : priority;
    }

    public ConditionOperator getConditionOperator() {
        return conditionOperator == null ? ConditionOperator.AND : conditionOperator;
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<Action> getEmailActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EMAIL))
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<Action> getErrorEmailActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.ERROR_EMAIL))
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public SubscriptionIdentifierType getSubscriptionIdentifier() {
        if(this.inttraCompanyId != null && this.inttraCompanyId > 0) {
            return SubscriptionIdentifierType.INTTRACompanyId;
        }

        if(Strings.isNullOrEmpty(this.ediId)) {
            return SubscriptionIdentifierType.EdiId;
        }

        if(Strings.isNullOrEmpty(this.ftpId)) {
            return SubscriptionIdentifierType.FtpId;
        }

        return SubscriptionIdentifierType.INTTRACompanyId; //Default to INTTRACompanyId
    }


    @JsonIgnore
    @DynamoDbIgnore
    public String getFirstContextCode() {
        if(this.conditions != null) {
            return this.conditions.stream().filter(Objects::nonNull).filter(condition -> TargetType.CONTEXT_CODE.equals(condition.getTargetType()))
                    .map(Condition::getValues).flatMap(List::stream).findFirst().orElse(null);
        }
        return null;
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<Action> getAperakWatermillActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.APERAK_WATERMILL))
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<Action> getWatermillActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EDI_WATERMILL))
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<Action> getWebhookActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.WEBHOOK))
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<Action> getEDIIDActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EDI))
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<Action> getAPERAKEDIIDActions(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.APERAK_EDI))
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<String> getEmails(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.EMAIL))
                .map(Action::getRefId)
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<String> getErrorEmail(){
        return  actions.stream()
                .filter(action -> action.getActionType().equals(ActionType.ERROR_EMAIL))
                .map(Action::getRefId)
                .collect(Collectors.toList());
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<String> getEdiIdDescription() {
        return ediIdDescription;
    }

    @DynamoDbIgnore
    @JsonIgnore
    public List<String> getAperakEdiIdDescription() {
        return aperakEdiIdDescription;
    }

}
