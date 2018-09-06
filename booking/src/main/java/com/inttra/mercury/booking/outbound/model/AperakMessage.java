package com.inttra.mercury.booking.outbound.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.Error;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionReference;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.Valid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class AperakMessage implements  Contract {

    @JsonProperty
    private BookingState bookingState;

    @JsonProperty
    @Valid
    private Date creationDate;

    @JsonProperty
    private String shipmentId;

    @Valid
    @JsonProperty
    private List<BRReference> references = new ArrayList<>();

    @Valid
    @JsonProperty
    private List<TransactionParty> parties = new ArrayList<>();

    @JsonProperty
    private List<Error> errors;

    @JsonIgnore
    private Optional<TransactionParty> getSinglePartyOfType(PartyRole pr) {
        return this.parties.stream().filter(x -> x.calcPartyRole() == pr).findFirst();
    }

    @JsonIgnore
    private String getPartyID(PartyRole pr) {
        return getSinglePartyOfType(pr).map(x -> x.getPartyINTTRACompanyId()).orElse(null);
    }

    @Override
    @JsonIgnore
    public String getCarrierId() {
        return getPartyID(PartyRole.Carrier);
    }

    @Override
    @JsonIgnore
    public String getShipperId() {
        return getPartyID(PartyRole.Shipper);
    }

    @Override
    @JsonIgnore
    public String getForwarderId() {
        return getPartyID(PartyRole.Forwarder);
    }

    @Override
    @JsonIgnore
    public String getBookerId() {
        return getPartyID(PartyRole.Booker);
    }

    @Override
    @JsonIgnore
    public Party getCarrier() {
        Optional<TransactionParty> party = getSinglePartyOfType(PartyRole.Carrier);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    @JsonIgnore
    public String getInttraReference() {
        return null;
    }

    @Override
    @JsonIgnore
    public void setInttraReference(String inttraReference) {

    }

    @Override
    @JsonIgnore
    public Party getBooker() {
        Optional<TransactionParty> party = getSinglePartyOfType(PartyRole.Booker);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    @JsonIgnore
    public BookingState getBookingStateValue() {
        return this.getBookingState();
    }

    @Override
    @JsonIgnore
    public String getCarrierReferenceNumber() {
        return null;
    }

    @Override
    @JsonIgnore
    public List<TransactionParty> getTransactionParties() {
        return this.parties;
    }

    @Override
    @JsonIgnore
    public List<Location> getTransactionLocations() {
        return Collections.EMPTY_LIST;
    }

    @Override
    @JsonIgnore
    public Contact getTransactionContact() {
        return null;
    }

    @Override
    @JsonIgnore
    public TransactionParty getParty(PartyRole partyRole) {
        Optional<TransactionParty> party = getSinglePartyOfType(partyRole);
        if (party.isPresent()) {
            return party.get();
        }
        return null;
    }

    @Override
    @JsonIgnore
    public List<TransactionReference> calcTransactionReferences() {
        return new ArrayList<>(Optional.ofNullable(references)
                .orElse(Collections.emptyList()));
    }

    @Override
    @JsonIgnore
    public List<TransportLeg> calcTrasnportLegs() {
        return Collections.EMPTY_LIST;
    }

    @Override
    @JsonIgnore
    public List<CargoLine> getCargoLines() {
        return Collections.EMPTY_LIST;
    }

    @Override
    @JsonIgnore
    public List<Equipment> calcEquipment(){
        return Collections.EMPTY_LIST;
    }

    @Override
    @JsonIgnore
    public Date getMessageDate() {
        return null;
    }
}
