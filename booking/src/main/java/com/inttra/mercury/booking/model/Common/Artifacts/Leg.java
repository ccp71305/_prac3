package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportMeansType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.Arrays;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@JsonPropertyOrder({
        "sequenceNumber",
        "stage",
        "carrierScac",
        "mode",
        "means",
        "vesselName",
        "lloydsCode",
        "vesselFlagCountry",
        "serviceName",
        "conveyanceNumber",
        "startLocation",
        "endLocation"
})
public class Leg implements TransportLeg {

    private String sequenceNumber;

    private TransportStageType stage;

    private String carrierScac;

    private TransportModeType mode;

    private TransportMeansType means;

    private String vesselName;

    private String lloydsCode;

    @Valid
    private Country vesselFlagCountry;

    private String serviceName;

    private String conveyanceNumber;

    private String SequenceNumber;

    @Valid
    private Location startLocation;

    @Valid
    private Location endLocation;
}
