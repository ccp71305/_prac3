package com.inttra.mercury.emailservice.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * Blacklist email entity for DynamoDB operations.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * </p>
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
@Table(name = "blacklisted_email")
@DynamoDbBean
public class BlacklistEmail implements Expires {

    private static final String TYPE_MANUAL = "Manual";
    private static final String NOT_APPLICABLE = "N/A";

    @NotNull
    @NotBlank
    @Valid
    private String emailAddress;

    @Valid
    private List<String> emailMessageStorageLink = new ArrayList<>();

    @Valid
    private String type;

    @Valid
    private String subType;

    @Valid
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date createdOn;

    @Valid
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    private Date expiresOn;

    @Valid
    private String createdBy;

    @Valid
    private String lastModifiedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "UTC")
    @Valid
    private Date lastModifiedOn;

    /**
     * Returns the partition key (email address).
     * 
     * @return the email address
     */
    @DynamoDbPartitionKey
    @DynamoDbAttribute("hashKey")
    public String getEmailAddress() {
        return emailAddress;
    }

    /**
     * Gets the subtype, returning N/A for manual type.
     * 
     * @return the subtype or N/A for manual entries
     */
    public String getSubType() {
        if (TYPE_MANUAL.equalsIgnoreCase(this.type)) {
            return NOT_APPLICABLE;
        }
        return this.subType;
    }

    /**
     * Gets the creation date with converter for DynamoDB serialization.
     * 
     * @return the creation date
     */
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    public Date getCreatedOn() {
        return createdOn;
    }

    /**
     * Gets the expiration date with converter for DynamoDB serialization.
     * 
     * @return the expiration date
     */
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    public Date getExpiresOn() {
        return expiresOn;
    }

    /**
     * Gets the last modified date with converter for DynamoDB serialization.
     * 
     * @return the last modified date
     */
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    public Date getLastModifiedOn() {
        return lastModifiedOn;
    }
}
