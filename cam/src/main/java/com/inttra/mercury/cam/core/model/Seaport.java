package com.inttra.mercury.cam.core.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Seaport {
    /**
     * Required field of seaport location id
     */
    @Min(1)
    private int locationId;

    /**
     * Corresponding UNLOC code, optional
     */
    private String unlocCode;

    private String portName;

    private int countryId;

    private String continent;

    public Seaport(int locationId) {
        this.locationId = locationId;
    }
}
