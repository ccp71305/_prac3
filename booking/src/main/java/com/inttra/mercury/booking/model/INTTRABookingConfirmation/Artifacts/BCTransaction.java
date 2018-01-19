package com.inttra.mercury.booking.model.INTTRABookingConfirmation.Artifacts;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransactionInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;



@Data
@NoArgsConstructor
@AllArgsConstructor
public class BCTransaction implements TransactionInfo {
    private List<String> generalComments = new ArrayList<String>();

    private List<String> carrierCommoditySummary = new ArrayList<String>();

    private List<String> carrierHazardousSummary = new ArrayList<String>();

    private List<String> vesselRateOfExchange = new ArrayList<String>();

    private List<String> carrierTermsAndConditions = new ArrayList<String>();

    private List<String> carrierReasonForChange = new ArrayList<String>();

    @Valid
    private List<BCTransactionLocation> transactionLocations =
        new ArrayList<BCTransactionLocation>();

    @Valid
    private List<BCCharge> acknowledgedCharges = new ArrayList<BCCharge>();

    @Valid
    private List<BCReference> references = new ArrayList<BCReference>();

    @Valid
    private List<BCTransactionParty> parties = new ArrayList<BCTransactionParty>();

    @Valid
    private List<BCLeg> transportLegs = new ArrayList<BCLeg>();

    @Valid
    private List<CargoLine> cargoLines = new ArrayList<CargoLine>();

    @Valid
    private List<BCEquipment> equipments = new ArrayList<BCEquipment>();

    private void addEquipment(BCEquipment equipment) {
        if (this.equipments == null) {
            this.equipments = new ArrayList<BCEquipment>();
        }
        this.equipments.add(equipment);
    }

    public void addCargoLine(CargoLine cargoLine) {
        if (this.cargoLines == null) {
            this.cargoLines = new ArrayList<CargoLine>();
        }
        this.cargoLines.add(cargoLine);
    }

    public void addTransportLeg(BCLeg leg) {
        if (this.transportLegs == null) {
            this.transportLegs = new ArrayList<BCLeg>();
        }
        this.transportLegs.add(leg);
    }

    public void addTransactionParties(BCTransactionParty party) {
        if (this.parties == null) {
            this.parties = new ArrayList<BCTransactionParty>();
        }
        this.parties.add(party);
    }

    public void addReference(BCReference reference) {
        if (this.references == null) {
            this.references = new ArrayList<BCReference>();
        }
        this.references.add(reference);
    }

    public void addCharge(BCCharge bcCharge) {
        if (this.acknowledgedCharges == null) {
            this.acknowledgedCharges = new ArrayList<BCCharge>();
        }
        this.acknowledgedCharges.add(bcCharge);
    }

    public void addTransactionLocation(BCTransactionLocation bcTransactionLocation) {
        if (this.transactionLocations == null) {
            this.transactionLocations = new ArrayList<BCTransactionLocation>();
        }
        this.transactionLocations.add(bcTransactionLocation);
    }

    public void addGeneralComment(String comment) {
        if (this.generalComments == null) {
            this.generalComments = new ArrayList<String>();
        }
        this.generalComments.add(comment);
    }

    @Override
    public List<LocationIdentifier> getTransactionLocationIdentifiers() {
        if (this.transactionLocations == null) {
            return null;
        }
        return this.transactionLocations
            .stream()
            .map(
                trn ->
                    new LocationIdentifier(
                        trn.getLocationType().getLocationType(),
                        trn.getIdentifierType(),
                        trn.getIdentifierValue()))
            .collect(Collectors.toList());
    }
}
