package com.inttra.mercury.cam.forecast.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIndexRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBRangeKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.allocation.model.Allocation;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import com.inttra.mercury.cam.core.model.TypedEntity;
import com.inttra.mercury.cam.core.model.Versioned;
import com.inttra.mercury.cam.core.validation.ContainerQuantity;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = Forecast.TABLE_NAME)
@JsonInclude(JsonInclude.Include.NON_NULL)
@JsonIgnoreProperties({"distinguishedName", "entityType"})
@EqualsAndHashCode(of = {"uniqueId", "distinguishedName"})
public class Forecast implements TenantSpecific, Versioned, Auditable, TypedEntity {
    public static final String TABLE_NAME = "forecast_allocations";

    public static final String HEADER_INDEX = "header-index";
    public static final String GLOBALPARTICIPANTID_INDEX = "globalParticipantId-index";

    @DynamoDBHashKey(attributeName = "uniqueId")
    private String uniqueId;

    @DynamoDBIndexHashKey(attributeName = "globalParticipantId", globalSecondaryIndexName = GLOBALPARTICIPANTID_INDEX)
    private int globalParticipantId;

    @DynamoDBIndexHashKey(globalSecondaryIndexName = HEADER_INDEX)
    @JsonIgnore
    private String headerHashKey;

    /**
     * Represents year and week in format YYYYWW, e.g 201701, 201752
     */
    @ValidYearAndWeek
    @DynamoDBIndexRangeKey(attributeName = "yearAndWeek", globalSecondaryIndexNames = {GLOBALPARTICIPANTID_INDEX, HEADER_INDEX})
    private int yearAndWeek;

    /**
     * Count of containers of type details.containerType (does not mean TEU).
     * Original qty required for edit dialog
     */
    @ContainerQuantity
    @DynamoDBAttribute
    private int quantity;

    /**
     * Count of TEU
     */
    @DynamoDBAttribute
    private float teuQuantity;

    @Valid
    @NotNull
    @DynamoDBAttribute
    private ForecastDetails details;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBVersionAttribute
    private Integer version;

    @DynamoDBIgnore
    private List<Allocation> allocations;

    @DynamoDBIgnore
    public Integer getAllocatedQuantity() {
        if (allocations != null) {
            return allocations.stream()
                    .mapToInt(Allocation::getQuantity)
                    .sum();
        }
        return null;
    }

    public void setAllocatedQuantity(Integer allocatedQuantity) {
        // ignore
    }

    @DynamoDBRangeKey
    private String distinguishedName;

    public String getDistinguishedName() {
        return TypedEntity.MAIN_ENTITY_TYPE;
    }

    public void setDistinguishedName(String distinguishedName) {
        // empty
    }
}
