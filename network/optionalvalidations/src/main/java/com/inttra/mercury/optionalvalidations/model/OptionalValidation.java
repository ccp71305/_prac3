package com.inttra.mercury.optionalvalidations.model;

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
import software.amazon.awssdk.enhanced.dynamodb.extensions.annotations.DynamoDbVersionAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

/**
 * Domain model for optional validations stored in DynamoDB.
 * Uses AWS SDK 2.x Enhanced Client annotations.
 */
@Table(name = "optionalvalidations")
@DynamoDbBean
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class OptionalValidation {

    private static final String OPTIONAL_VALIDATION_DEFAULT_VALIDATION_TYPE = "error";
    private static final String OPTIONAL_VALIDATION_COMPANY_ID_MODULE_TYPE_INDEX = "company_id_module_type_index";

    private String hashKey;
    
    @Valid
    @NotNull
    private Integer inttraCompanyId;

    @Valid
    @NotNull
    private ModuleType moduleType;

    private String ruleName;
    private Integer version;
    private Audit audit;
    private List<Condition> conditions = new ArrayList<Condition>();
    private ConditionOperator conditionOperator;
    private RuleParameters ruleParameters;
    
    @Valid
    @Builder.Default
    private Boolean activeFlag = true;
    
    private String validationType;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("hashKey")
    public String getHashKey() {
        return hashKey;
    }

    @GsiConfig(indexName = OPTIONAL_VALIDATION_COMPANY_ID_MODULE_TYPE_INDEX, projection = ProjectionType.KEYS_ONLY)
    @DynamoDbSecondaryPartitionKey(indexNames = {OPTIONAL_VALIDATION_COMPANY_ID_MODULE_TYPE_INDEX})
    public ModuleType getModuleType() {
        return moduleType;
    }

    @DynamoDbSecondarySortKey(indexNames = {OPTIONAL_VALIDATION_COMPANY_ID_MODULE_TYPE_INDEX})
    public Integer getInttraCompanyId() {
        return inttraCompanyId;
    }

    @DynamoDbVersionAttribute
    public Integer getVersion() {
        return version;
    }

    public Boolean getActiveFlag() {
        return activeFlag == null ? true : activeFlag;
    }

    public String getValidationType() {
        return Strings.isNullOrEmpty(this.validationType) ? OPTIONAL_VALIDATION_DEFAULT_VALIDATION_TYPE : this.validationType;
    }

    @DynamoDbIgnore
    @JsonIgnore
    public static String getIndexName() {
        return OPTIONAL_VALIDATION_COMPANY_ID_MODULE_TYPE_INDEX;
    }
}
