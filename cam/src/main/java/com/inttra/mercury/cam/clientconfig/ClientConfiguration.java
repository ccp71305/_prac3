package com.inttra.mercury.cam.clientconfig;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBAttribute;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBHashKey;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTable;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBVersionAttribute;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.model.Versioned;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBTable(tableName = "clientconfiguration")
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ClientConfiguration implements Versioned, Auditable {

    @DynamoDBHashKey(attributeName = "globalParticipantId")
    private int globalParticipantId;

    @Valid
    @Min(-8)
    @Max(8)
    private int forecastDefaultStartWeek;

    @Valid
    @Min(1)
    @Max(52)
    @DynamoDBAttribute
    private int cutoffWeek;

    @Valid
    @Min(0)
    @Max(6)
    @DynamoDBAttribute
    private int cutoffDay;

    @DynamoDBAttribute
    private Audit audit;

    @DynamoDBVersionAttribute
    private Integer version;
}
