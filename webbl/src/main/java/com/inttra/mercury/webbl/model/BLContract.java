package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.webbl.model.types.Channel;
import com.inttra.mercury.webbl.model.types.DocumentType;
import com.inttra.mercury.webbl.model.types.MoveType;
import com.inttra.mercury.webbl.model.types.ServiceType;
import com.inttra.mercury.webbl.model.types.State;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;


@Data
@NoArgsConstructor
@DynamoDbBean
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BLContract {
    private State state;

    private DocumentType documentType;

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