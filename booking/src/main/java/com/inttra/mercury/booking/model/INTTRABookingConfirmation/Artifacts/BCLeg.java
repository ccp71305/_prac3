package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportMeansType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BCLeg {

    private String sequenceNumber;

    @DynamoDBTypeConvertedEnum
    private TransportStageType stage;

    private String carrierScac;

    @DynamoDBTypeConvertedEnum 
    private TransportModeType mode;

    @DynamoDBTypeConvertedEnum 
    private TransportMeansType means;

    private String vesselName;

    private String lloydsCode;

    @Valid
    private Country vesselFlagCountry;

    private String conveyanceNumber;

    @Valid
    private TransportLocation startLocation;

    @Valid
    private TransportLocation endLocation;
}

