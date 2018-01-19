package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.CargoLine;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransactionInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import javax.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
@Builder
public class BRTransaction implements TransactionInfo {

    private List<String> generalComments = new ArrayList<String>();

    private List<String> routingInstructions = new ArrayList<String>();

    @Valid
    private List<BRTransactionLocation> transactionLocations
        = new ArrayList<BRTransactionLocation>();

    @Valid
    private List<BRCharge> charges = new ArrayList<BRCharge>();

    @Valid
    private List<BRReference> references = new ArrayList<BRReference>();

    @Valid
    private List<BRTransactionParty> parties = new ArrayList<BRTransactionParty>();

    @Valid
    private List<BRLeg> transportLegs = new ArrayList<BRLeg>();

    @Valid
    private List<CargoLine> cargoLines = new ArrayList<CargoLine>();

    @Valid
    private List<BREquipment> equipments = new ArrayList<BREquipment>();

    public void addGeneralComment(String comment) {
        if (this.generalComments == null) {
            this.generalComments = new ArrayList<String>();
        }
        this.generalComments.add(comment);
    }

    public void addRoutingInstruction(String routingInstruction) {
        if (this.routingInstructions == null) {
            this.routingInstructions = new ArrayList<String>();
        }
        this.routingInstructions.add(routingInstruction);
    }

    public void addReference(BRReference reference) {
        if (this.references == null) {
            this.references = new ArrayList<BRReference>();
        }
        this.references.add(reference);
    }

    public void addTransactionParty(BRTransactionParty transactionParty) {
        if (this.parties == null) {
            this.parties = new ArrayList<BRTransactionParty>();
        }
        this.parties.add(transactionParty);
    }

    public void addTransportLeg(BRLeg leg) {
        if (this.transportLegs == null) {
            this.transportLegs = new ArrayList<BRLeg>();
        }
        this.transportLegs.add(leg);
    }

    public void addCargoLine(CargoLine cargoLine) {
        if (this.cargoLines == null) {
            this.cargoLines = new ArrayList<CargoLine>();
        }
        this.cargoLines.add(cargoLine);
    }

    public void addEquipment(BREquipment equipment) {
        if (this.equipments == null) {
            this.equipments = new ArrayList<BREquipment>();
        }
        this.equipments.add(equipment);
    }

    public void addCharge(BRCharge brCharge) {
        if (this.charges == null) {
            this.charges = new ArrayList<BRCharge>();
        }
        this.charges.add(brCharge);
    }

    public void addTransactionLocation(BRTransactionLocation brTransactionLocation) {
        if (this.transactionLocations == null) {
            this.transactionLocations = new ArrayList<BRTransactionLocation>();
        }
        this.transactionLocations.add(brTransactionLocation);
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
