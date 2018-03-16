package com.inttra.mercury.booking.inbound.decline;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCCharge;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCEquipment;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCLeg;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCPendingReasonType;
import com.inttra.mercury.booking.inbound.confirmation.types.BCSplitReason;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.ManifestFiler;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingConfirmationStateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BookingResponseType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.MoveType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.apache.http.MethodNotSupportedException;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@DynamoDBDocument
@Data
@NoArgsConstructor
public class DeclineMessage implements Contract {

    @DynamoDBTypeConvertedEnum
    @JsonProperty
    @Valid
    private BookingConfirmationStateType bookingState;

    @JsonProperty
    private String senderID;

    @JsonProperty
    private String payloadID;

    @JsonProperty
    @Valid
    private Date messageDate;

    @JsonProperty
    @Valid
    private Date creationDate;

    @JsonProperty
    private String inttraReference;

    @JsonProperty
    @Valid
    private List<TransactionParty> parties = new ArrayList<TransactionParty>();

    @JsonProperty
    private String carrierReferenceNumber;

    @Valid
    @JsonProperty
    private Contact transactionContact;

    @JsonProperty
    @Valid
    private List<String> carrierComments = new ArrayList<String>();

    @JsonProperty
    private Boolean splitIndicator;

    @JsonProperty
    private String splitParentInttraReference;

    @JsonProperty
    private String splitReason;

    @JsonProperty
    private String splitDescription;

    @JsonProperty
    private String splitSpecifics;


    @JsonIgnore
    @DynamoDBIgnore
    private TransactionParty getSingleParty(PartyRole partyRole){
        return this.parties.stream()
                .filter(party -> party.getPartyRole().equals(partyRole))
                .findFirst()
                .orElse(null);
    }

    @DynamoDBIgnore
    @JsonIgnore
    public BookingState getBookingStateValue() {
        if (bookingState != null) {
            return bookingState.getValue();
        }
        else {
            return null;
        }
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getCarrierId() {
        TransactionParty party = getSingleParty(PartyRole.Carrier);
        if(party != null){
            return party.getPartyId();
        }
        return null;

    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getShipperId() {
        TransactionParty party = getSingleParty(PartyRole.Shipper);
        if(party != null){
            return party.getPartyId();
        }
        return null;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getForwarderId() {
        TransactionParty party = getSingleParty(PartyRole.Forwarder);
        if(party != null){
            return party.getPartyId();
        }
        return null;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getBookerId() {
        TransactionParty party = getSingleParty(PartyRole.Booker);
        if(party != null){
            return party.getPartyId();
        }
        return null;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public Party getCarrier() {
        return getSingleParty(PartyRole.Carrier);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public String getCarrierReferenceNumber() {
        return  this.carrierReferenceNumber;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public Party getBooker() {
        return getSingleParty(PartyRole.Booker);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public Party getParty(PartyRole partyRole) {
        return  getSingleParty(partyRole);
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<TransactionParty> getTransactionParties() {
        return this.parties;
    }

    @Override
    public List<Location> getTransactionLocations() {
        return null;
    }

    @Override
    public String getShipmentId() {
        return null;
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<TransactionReference> calcTransactionReferences() {
        return Collections.emptyList();
    }

    @Override
    @JsonIgnore
    @DynamoDBIgnore
    public List<TransportLeg> calcTrasnportLegs() {
        return Collections.emptyList();
    }
}
