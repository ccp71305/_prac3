package com.inttra.mercury.cargo.visibility.model;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.networkservices.geography.model.Country;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
@DynamoDBDocument
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransportLeg {

    private String sequenceNumber;

    @DynamoDBTypeConvertedEnum
    private TransportStageType stage;

    private String carrierScac;

    @DynamoDBTypeConvertedEnum
    private TransportModeType mode;

    @DynamoDBTypeConvertedEnum
    private TransportMeansType means;

    @DynamoDBTypeConvertedEnum
    private TransportMode transportMode;

    private String meansDescription;

    private String vesselName;

    private String lloydsCode;

    @DynamoDBIgnore
    private Country vesselFlagCountry;

    private String serviceName;

    private String conveyanceNumber;

    private String SequenceNumber;

    private Location startLocation;

    private Location endLocation;
}
