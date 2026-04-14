package com.inttra.mercury.booking.rapidreservation.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.booking.dynamodb.Audit;
import com.inttra.mercury.booking.dynamodb.converter.AuditAttributeConverter;
import com.inttra.mercury.booking.dynamodb.converter.ConditionListAttributeConverter;
import com.inttra.mercury.booking.dynamodb.converter.RangeAttributeConverter;
import com.inttra.mercury.cloudsdk.database.annotation.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import software.amazon.awssdk.enhanced.dynamodb.extensions.annotations.DynamoDbVersionAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbConvertedBy;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbSortKey;

import java.util.List;

/**
 * DynamoDB entity for Rapid Reservation configuration.
 * Migrated to AWS SDK 2.x Enhanced Client.
 */
@Table(name = "RapidReservation")
@DynamoDbBean
@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RapidReservation {

    private String inttraCompanyId;
    private String name;
    private List<Condition> conditionList;
    private Range range1;
    private Range range2;
    private String prefix;
    private String suffix;
    private Long version;
    private Long lastUsedValue;
    private Audit audit;
    private String paddingCharacter;
    private Integer valueMaxLength;

    @DynamoDbPartitionKey
    @DynamoDbAttribute("inttraCompanyId")
    public String getInttraCompanyId() {
        return this.inttraCompanyId;
    }

    @DynamoDbSortKey
    @DynamoDbAttribute("name")
    public String getName() {
        return this.name;
    }

    @DynamoDbConvertedBy(ConditionListAttributeConverter.class)
    @DynamoDbAttribute("conditionList")
    public List<Condition> getConditionList() {
        return conditionList;
    }

    @DynamoDbConvertedBy(RangeAttributeConverter.class)
    @DynamoDbAttribute("range1")
    public Range getRange1() {
        return range1;
    }

    @DynamoDbConvertedBy(RangeAttributeConverter.class)
    @DynamoDbAttribute("range2")
    public Range getRange2() {
        return range2;
    }

    @DynamoDbAttribute("prefix")
    public String getPrefix() {
        return prefix;
    }

    @DynamoDbAttribute("suffix")
    public String getSuffix() {
        return suffix;
    }

    @DynamoDbVersionAttribute
    @DynamoDbAttribute("version")
    public Long getVersion() {
        return version;
    }

    @DynamoDbAttribute("lastUsedValue")
    public Long getLastUsedValue() {
        return lastUsedValue;
    }

    @DynamoDbConvertedBy(AuditAttributeConverter.class)
    @DynamoDbAttribute("audit")
    public Audit getAudit() {
        return audit;
    }

    @DynamoDbAttribute("paddingCharacter")
    public String getPaddingCharacter() {
        return paddingCharacter;
    }

    @DynamoDbAttribute("valueMaxLength")
    public Integer getValueMaxLength() {
        return valueMaxLength;
    }

    @JsonIgnore
    public boolean hasConditions() {
        return (this.conditionList != null && !this.conditionList.isEmpty());
    }

    @JsonIgnore
    public boolean hasRange() {
        return (this.range1 != null || this.range2 != null);
    }

    /**
     * @deprecated Use getInttraCompanyId() instead. Kept for backward compatibility.
     */
    @Deprecated
    @JsonIgnore
    public String getHashKey() {
        return this.inttraCompanyId;
    }

    /**
     * @deprecated Use setInttraCompanyId() instead. Kept for backward compatibility.
     */
    @Deprecated
    public void setHashKey(String hashKey) {
        this.inttraCompanyId = hashKey;
    }

    /**
     * @deprecated Use getName() instead. Kept for backward compatibility.
     */
    @Deprecated
    @JsonIgnore
    public String getSortKey() {
        return this.name;
    }

    /**
     * @deprecated Use setName() instead. Kept for backward compatibility.
     */
    @Deprecated
    public void setSortKey(String sortKey) {
        this.name = sortKey;
    }
}
