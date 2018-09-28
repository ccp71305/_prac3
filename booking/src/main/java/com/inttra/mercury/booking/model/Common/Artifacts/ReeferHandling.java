package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class ReeferHandling {

    private String comments;

    private boolean equipmentControlledAtmosphere;

    private boolean superFreezerService;

    private boolean genSetRequired;

    private boolean humidity;

    private Integer numberOfUSDProbesForIctService;

    private boolean inTransitColdSterilization;

    private Integer numberOfTemperatureProbesRequested;

    private String temperatureVariance;

    private boolean ventClosed;

    private boolean ventOpened;
}
