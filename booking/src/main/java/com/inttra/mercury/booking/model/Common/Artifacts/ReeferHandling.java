package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Size;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class ReeferHandling {
    @JsonIgnore
    public static final String ERROR_999990 = "999990";

    @Size(max = 1024, message = ERROR_999990)
    private String comments;

    private boolean equipmentControlledAtmosphere;

    private boolean superFreezerService;

    private boolean genSetRequired;

    private boolean humidity;

    private Integer numberOfUSDProbesForIctService;

    private boolean inTransitColdSterilization;

    private Integer numberOfTemperatureProbesRequested;

    @Size(max = 512, message = ERROR_999990)
    private String temperatureVariance;

    private boolean ventClosed;

    private boolean ventOpened;
}
