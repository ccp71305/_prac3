package com.inttra.mercury.sso.common.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.google.common.base.Strings;
import com.inttra.mercury.cloudsdk.database.annotation.TTL;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import com.inttra.mercury.cloudsdk.database.converter.DateEpochSecondAttributeConverter;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeSerializer;
import com.inttra.mercury.cloudsdk.database.converter.OffsetDateTimeTypeConverter;
import com.inttra.mercury.utils.sso.DynamoDBJsonToMapAttributeConverter;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbIgnore;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import jakarta.validation.constraints.NotEmpty;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

import static com.inttra.mercury.sso.oauth.common.Constants.DESTINATION_URL;

/**
 * SSO message detail entity for DynamoDB operations.
 * <p>
 * Uses AWS SDK v2 Enhanced Client with cloud-sdk annotations.
 * Composite key: messageId (partition key) + messageType (sort key).
 * Includes TTL support.
 * </p>
 */
@Data
@JsonIgnoreProperties(ignoreUnknown=true)
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "sso_message_detail")
@DynamoDbBean
public class SSOMessageDetail {

    @NotEmpty
    private String messageId;

    @NotEmpty
    private String authenticationProviderId;

    @NotEmpty
    private SSOType ssoType;

    @NotEmpty
    private String messageType;

    private Map<String, String> details;

    @TTL(name="expiresOn")
    private Date expiresOn;

    private OffsetDateTime createdDateUtc;

    /**
     * Returns the partition key (message ID).
     *
     * @return the message ID
     */
    @DynamoDbPartitionKey
    public String getMessageId() {
        return messageId;
    }

    /**
     * Returns the sort key (message type).
     *
     * @return the message type
     */
    @DynamoDbSortKey
    public String getMessageType() {
        return messageType;
    }

    /**
     * Details map with JSON serialization.
     *
     * @return the details map
     */
    @DynamoDbConvertedBy(DynamoDBJsonToMapAttributeConverter.class)
    public Map<String, String> getDetails() {
        return details;
    }

    /**
     * TTL attribute in epoch seconds.
     *
     * @return the expiration date
     */
    @JsonIgnore
    @DynamoDbConvertedBy(DateEpochSecondAttributeConverter.class)
    public Date getExpiresOn() {
        return expiresOn;
    }

    /**
     * Created date with a custom converter.
     *
     * @return the created date
     */
    @DynamoDbConvertedBy(OffsetDateTimeTypeConverter.class)
    @JsonSerialize(using = OffsetDateTimeSerializer.class)
    public OffsetDateTime getCreatedDateUtc() {
        return createdDateUtc;
    }

    @DynamoDbIgnore
    @JsonIgnore
    public String getDestinationUrl() {
        if(details != null && !details.isEmpty()) {
            return details.getOrDefault(DESTINATION_URL, null);
        }
        return null;
    }

    @DynamoDbIgnore
    @JsonIgnore
    public String getEncodedDestinationUrl() {
        return Strings.nullToEmpty(URLEncoder.encode(
            Base64.getEncoder().encodeToString(getDestinationUrl().getBytes(StandardCharsets.UTF_8)), StandardCharsets.UTF_8));
    }
}
