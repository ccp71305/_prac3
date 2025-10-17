package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.inttra.mercury.cloudsdk.database.annotation.DynamoDbField;
import com.inttra.mercury.cloudsdk.database.annotation.DynamoDBStream;
import com.inttra.mercury.cloudsdk.database.annotation.GsiConfig;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.api.id.EntityId;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeSerializer;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.registration.config.AuditConverter;
import com.inttra.mercury.registration.converters.MessageLogListConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondaryPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSecondarySortKey;
import software.amazon.awssdk.services.dynamodb.model.ProjectionType;
import software.amazon.awssdk.services.dynamodb.model.StreamViewType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.time.Clock;

import static com.inttra.mercury.registration.model.Constants.REG_STATUS_SUBMITTED_ON_INDEX_NAME;

import static com.inttra.mercury.registration.model.ProjectionType.DASHBOARD;
import static com.inttra.mercury.registration.model.ProjectionType.EXPORT;

/**
 * Cloud-SDK compatible registration detail entity for DynamoDB operations.
 *
 * Migrated from AWS SDK 1.x RegistrationDetail to use cloud-sdk-api interfaces
 * and cloud-sdk-aws implementations.
 *
 * @since 1.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "RegistrationDetail")
@DynamoDBStream(StreamViewType.KEYS_ONLY)
@JsonIgnoreProperties(ignoreUnknown = true)
@DynamoDbBean
public class RegistrationDetail implements EntityId {
    
    /**
     * Primary key - auto-generated registration ID
     */
    @DynamoDbField("registrationId")
    @Projections(type = {DASHBOARD})
    @lombok.Getter(lombok.AccessLevel.NONE) // Use a manually written getter below
    private String registrationId;
    
    @DynamoDbField("version")
    @Projections(type = {DASHBOARD})
    private Integer version;
    
    @DynamoDbField("companyName")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String companyName;
    
    @DynamoDbField("companyRole")
    @NotNull()
    @Projections(type = {DASHBOARD, EXPORT})
    private CompanyRole companyRole;
    
    @DynamoDbField("scacCode")
    @Projections(type = {DASHBOARD, EXPORT})
    private String scacCode;
    
    @DynamoDbField("streetAddress")
    @NotBlank()
    @Size(max = 40)
    @Projections(type = {DASHBOARD, EXPORT})
    private String streetAddress;
    
    @DynamoDbField("streetAddress2")
    @Size(max = 40)
    @Projections(type = {DASHBOARD, EXPORT})
    private String streetAddress2;
    
    @DynamoDbField("countryCode")
    @NotBlank()
    @Projections(type = {DASHBOARD})
    private String countryCode;
    
    @DynamoDbField("countryName")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String countryName;
    
    @DynamoDbField("subdivisionName")
    @Projections(type = {DASHBOARD, EXPORT})
    private String subdivisionName;
    
    @DynamoDbField("cityCode")
    @Projections(type = {DASHBOARD})
    private String cityCode;
    
    @DynamoDbField("cityName")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String cityName;
    
    @DynamoDbField("postalCode")
    @Projections(type = {DASHBOARD, EXPORT})
    private String postalCode;
    
    @DynamoDbField("taxId")
    @Projections(type = {DASHBOARD, EXPORT})
    private String taxId;
    
    @DynamoDbField("firstName")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String firstName;
    
    @DynamoDbField("lastName")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String lastName;
    
    @DynamoDbField("businessEmail")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String businessEmail;
    
    @DynamoDbField("phoneNumber")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String phoneNumber;
    
    @DynamoDbField("preferredLanguage")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String preferredLanguage;
    
    @DynamoDbField("jobLevel")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String jobLevel;
    
    @DynamoDbField("jobFunction")
    @NotBlank()
    @Projections(type = {DASHBOARD, EXPORT})
    private String jobFunction;
    
    @DynamoDbField("termsOfServiceChecked")
    @Projections(type = {DASHBOARD, EXPORT})
    private boolean termsOfServiceChecked;
    
    @DynamoDbField("communicationConsentChecked")
    @Projections(type = {DASHBOARD, EXPORT})
    private boolean communicationConsentChecked;
    
    @DynamoDbField("inttraCompanyId")
    @Projections(type = {DASHBOARD, EXPORT})
    private String inttraCompanyId;
    
    /**
     * Global Secondary Index - Registration Status and Submitted On
     */
    @DynamoDbField("registrationStatus")
    @Projections(type = {DASHBOARD, EXPORT})
    private RegistrationStatus registrationStatus;
    
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    @DynamoDbField("submittedOn")
    @Projections(type = {DASHBOARD, EXPORT})
    private OffsetDateTime submittedOn;
    
    @DynamoDbField("audit")
    @Projections(type = {DASHBOARD})
    private Audit audit;
    
    @DynamoDbField("assignedToUserId")
    @Projections(type = {DASHBOARD, EXPORT})
    private String assignedToUserId;
    
    @DynamoDbField("assignedToUser")
    @Projections(type = {DASHBOARD, EXPORT})
    private String assignedToUser;
    
    @DynamoDbField("expiresOn")
    private Date expiresOn;
    
    @DynamoDbField("activityMessageLogs")
    @Projections(type = {DASHBOARD, EXPORT})
    private List<MessageLog> activityMessageLogs;
    
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @Projections(type = {EXPORT})
    private String logMessage;
    
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    @DynamoDbField("approvedOn")
    @Projections(type = {EXPORT})
    private OffsetDateTime approvedOn;
    
    @Override
    @JsonIgnore
    public boolean isValid() {
        return registrationId != null && !registrationId.trim().isEmpty();
    }
    
    /**
     * Returns the registration ID (primary key).
     * Manually written to add DynamoDB annotations for Enhanced Client compatibility.
     */
    @DynamoDbPartitionKey
    @DynamoDbAttribute("registrationId")
    public String getRegistrationId() {
        return registrationId;
    }
    
    /**
     * Log message . Note: Audit log should be set before calling this method.
     *
     * @param messageLog the message to log
     * @param audit the audit information
     */
    @DynamoDbIgnore
    public void addToMessageLog(final String messageLog, final Audit audit) {
        if (activityMessageLogs == null) {
            activityMessageLogs = new ArrayList<>();
        }
        
        final int logVersion = activityMessageLogs.isEmpty() ? 1 : activityMessageLogs.size() + 1;
        
        activityMessageLogs.add(
            MessageLog.builder()
                .version(logVersion)
                .message(messageLog)
                .loggedById(logVersion == 1 ? audit.getCreatedById() : audit.getLastModifiedById())
                .loggedByName(logVersion == 1 ? audit.getCreatedBy() : audit.getLastModifiedBy())
                .loggedOn(OffsetDateTime.now(Clock.systemUTC()))
                .build());
    }
    
    /**
     * Gets the user's full name
     */
    @DynamoDbIgnore
    @JsonIgnore
    public String getUserFullName() {
        return String.join(" ", Arrays.asList(firstName, lastName));
    }
    
    /**
     * GSI partition key for RegStatusSubmittedOnIndex
     * Configured to project assignedToUserId attribute to match legacy behavior
     *
     * Note: The Enhanced Client discovers index keys via annotations on the actual bean properties.
     * Therefore, we annotate the real getter used for the attribute name "registrationStatus".
     */
    @GsiConfig(
        indexName = REG_STATUS_SUBMITTED_ON_INDEX_NAME,
        projection = ProjectionType.INCLUDE,
        projectedAttributes = {"assignedToUserId"}
    )
    @DynamoDbSecondaryPartitionKey(indexNames = REG_STATUS_SUBMITTED_ON_INDEX_NAME)
    public RegistrationStatus getRegistrationStatus() {
        return registrationStatus;
    }

    /**
     * Helper method previously used for GSI mapping. Ignored by Enhanced Client to avoid schema conflicts.
     */
    @DynamoDbIgnore
    @JsonIgnore
    public RegistrationStatus getRegistrationStatusForGSI() {
        return registrationStatus;
    }

    /**
     * GSI sort key for RegStatusSubmittedOnIndex
     *
     * Note: Annotate the actual bean getter for "submittedOn" so TableSchema.fromBean picks it up.
     */
    @DynamoDbSecondarySortKey(indexNames = REG_STATUS_SUBMITTED_ON_INDEX_NAME)
    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    public OffsetDateTime getSubmittedOn() {
        return submittedOn;
    }

    /**
     * Helper method previously used for GSI mapping. Ignored by Enhanced Client to avoid schema conflicts.
     */
    @DynamoDbIgnore
    @JsonIgnore
    public OffsetDateTime getSubmittedOnForGSI() {
        return submittedOn;
    }
    
    /**
     * Gets the expiration time for TTL functionality
     * Maintains compatibility with original TimeToLive interface
     */
    @JsonIgnore
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    public Date getExpiresOn() {
        return expiresOn;
    }
    
    
    /**
     * Getter for approvedOn with custom converter for DynamoDB serialization
     */
    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    public OffsetDateTime getApprovedOn() {
        return approvedOn;
    }
    
    @DynamoDbConvertedBy(MessageLogListConverter.class)
    public List<MessageLog> getActivityMessageLogs() {
        return activityMessageLogs;
    }
    
    @DynamoDbConvertedBy(AuditConverter.class)
    public Audit getAudit() {
        return audit;
    }
}
