package com.inttra.mercury.blfeed.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.blfeed.model.types.Channel;
import com.inttra.mercury.blfeed.model.types.DocumentType;
import com.inttra.mercury.blfeed.model.types.MoveType;
import com.inttra.mercury.blfeed.model.types.ServiceType;
import com.inttra.mercury.blfeed.model.types.State;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;


@Data
@NoArgsConstructor
@DynamoDBDocument
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BLContract {
    private State state;

    private DocumentType documentType;

    @DynamoDBTypeConvertedEnum
    private Channel channel;

    private Date messageDate;

    private Date messageDatetime;

    private Date creationDate;

    private Date receivedForShipmentDate;

    private Date shippedOnBoardDate;

    private String declaredValue;

    private String declaredValueCurrency;

    private String inttraReference;

    private String shipmentId;

    private String versionId;

    private MoveType moveType;

    private ServiceType serviceType;

    private BigInteger totalEquipmentCount;

    private BigInteger totalPackageCount;

    private Weight totalGrossWeight;

    private Volume totalGrossVolume;

    private List<Reference> references = new ArrayList<>();

    private List<TransactionParty> parties = new ArrayList<>();

    private List<Location> transactionLocations = new ArrayList<>();

    private List<PackageDetails> packageDetails = new ArrayList<>();

    private List<Equipment> equipments = new ArrayList<>();

    private List<Transport> transports = new ArrayList<>();

    private List<String> generalComments = new ArrayList<>();

}