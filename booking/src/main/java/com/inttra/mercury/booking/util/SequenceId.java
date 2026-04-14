package com.inttra.mercury.booking.util;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.extensions.annotations.DynamoDbVersionAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;

/**
 * DynamoDB entity for sequence ID generation with optimistic locking.
 * Migrated to AWS SDK 2.x Enhanced Client.
 */
@Table(name = "SequenceId")
@DynamoDbBean
@Data
@NoArgsConstructor
@EqualsAndHashCode
public class SequenceId {

    private String keyId;
    private Long id;
    private Long version;

    public SequenceId(String keyId, Long id, Long version) {
        this.keyId = keyId;
        this.id = id;
        this.version = version;
    }

    public SequenceId(String keyId, Long id) {
        this.keyId = keyId;
        this.id = id;
    }

    @DynamoDbPartitionKey
    @DynamoDbAttribute("keyId")
    public String getKeyId() {
        return this.keyId;
    }

    @DynamoDbAttribute("id")
    public Long getId() {
        return id;
    }

    @DynamoDbVersionAttribute
    @DynamoDbAttribute("version")
    public Long getVersion() {
        return version;
    }

    /**
     * @deprecated Use getKeyId() instead. Kept for backward compatibility.
     */
    @Deprecated
    @JsonIgnore
    public String getHashKey() {
        return this.keyId;
    }

    /**
     * @deprecated Use setKeyId() instead. Kept for backward compatibility.
     */
    @Deprecated
    public void setHashKey(String hashKey) {
        this.keyId = hashKey;
    }
}