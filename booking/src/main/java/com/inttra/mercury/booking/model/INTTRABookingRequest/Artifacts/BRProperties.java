package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Volume;
import com.inttra.mercury.booking.model.Common.Artifacts.Weight;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PartyIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.ServiceType;

import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@DynamoDBDocument
public class BRProperties {

    private String senderID;

    private String payloadID;

    private Date messageDate;

    private Date creationDate;

    private String inttraReference;

    private String currentVersionIdentifier;

    private BigInteger transactionSequence;

    private String bookingId;

    private String carrierReferenceNumber;

    private String shipmentId;

    @Valid
    private Contact transactionContact;

    private String contractVersion;

    @Valid
    private List<PartyIdentifier> partiesWithAccess = new ArrayList<PartyIdentifier>();

    private BigInteger totalEquipmentCount;

    private BigInteger totalPackageCount;

    @Valid
    private Weight totalGrossWeight;

    @Valid
    private Volume totalGrossVolume;

    private Boolean cargoHazardousIndicator;

    private Boolean cargoControlledEnvironmentIndicator;

    private Boolean cargoEnvironmentalPollutantIndicator;

    private Boolean cargoOutofGaugeIndicator;

    @DynamoDBTypeConvertedEnum 
    private MoveType moveType;

    @DynamoDBTypeConvertedEnum 
    private ServiceType serviceType;

    @Valid
    private ManifestFiler complianceDetails;

    public void addPartyWithAccess(PartyIdentifier partyIdentifier) {
        if (this.partiesWithAccess == null) {
            this.partiesWithAccess = new ArrayList<PartyIdentifier>();
        }
        this.partiesWithAccess.add(partyIdentifier);
    }
}
