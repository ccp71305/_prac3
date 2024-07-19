package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportMeansType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Size;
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
    public static final String ERROR_999990 = "999990";

    @ApiModelProperty(value = "The index of the leg in a sequence of legs. Natural Number - Must be positive number greater than 0.")
    private String sequenceNumber;

    private TransportStageType stage;

    @Size(max = 4, message = ERROR_999990)
    private String carrierScac;

    private TransportModeType mode;

    private TransportMeansType means;

    @Size(max = 17, message = ERROR_999990)
    private String meansDescription;

    @Size(max = 35, message = ERROR_999990)
    private String vesselName;

    @Size(max = 9, message = ERROR_999990)
    private String lloydsCode;

    @Valid
    private Country vesselFlagCountry;

    private String serviceName;

    @Size(max = 17, message = ERROR_999990)
    private String conveyanceNumber;

    private String SequenceNumber;

    @Valid
    private Location startLocation;

    @Valid
    private Location endLocation;
}
