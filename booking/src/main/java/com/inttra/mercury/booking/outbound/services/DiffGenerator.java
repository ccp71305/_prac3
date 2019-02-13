package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.PackageDetails;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ObjectRemoved;
import org.javers.core.diff.changetype.ValueChange;

import javax.ws.rs.core.MultivaluedHashMap;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static com.inttra.mercury.booking.inbound.BookingProcessorTask.customDeserialize;
import static org.javers.core.diff.ListCompareAlgorithm.LEVENSHTEIN_DISTANCE;

@AllArgsConstructor
@Data
public class DiffGenerator {

    private Javers javers;

    public DiffGenerator() {
        this.javers = JaversBuilder.javers()
                .withListCompareAlgorithm(LEVENSHTEIN_DISTANCE)
                .build();
    }

    public MultivaluedHashMap<String, String> differences(Booking booking) {
        MultivaluedHashMap<String, String> diff = new MultivaluedHashMap<>();

        Contract inContract = booking.getDetails().get(booking.getDetails().size() - 1).getPayload();
        Contract previousContract = booking.getDetails().get(booking.getDetails().size() - 2).getPayload();

        //compare parties
        diff.put("Parties",compareParties(previousContract.getTransactionParties(),inContract.getTransactionParties()));

        //compare Equipment
        diff.put("Equipment", compareEquipment(previousContract.calcEquipment(), inContract.calcEquipment()));
        return diff;
    }

    //compare party List and produces differences list of strings
    private List<String> compareParties(List<TransactionParty> previousParties, List<TransactionParty> presentParties) {

        Diff diff = this.javers.compareCollections(previousParties, presentParties, TransactionParty.class);
        if (diff.getChanges().size() > 0) {
            List<String> changes = new ArrayList<>();

            returnDeletedChanges(diff).forEach(removed -> {
                if ((removed.getAffectedGlobalId()).getTypeName().equals("com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty")) {
                    if(removed.getAffectedObject().isPresent()){
                        changes.add(((TransactionParty)removed.getAffectedObject().get()).getPartyRole() + " Removed");
                     }

                }
            });

            returnNewObjects(diff).forEach(added -> {
                if ((added.getAffectedGlobalId()).getTypeName().equals("com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty")) {
                    if(added.getAffectedObject().isPresent()){
                        changes.add(((TransactionParty)added.getAffectedObject().get()).getPartyRole() + " Added");
                    }
                }
            });
            return changes;
        }

        return Collections.emptyList();
    }

    //compare reference List and produces differences list of strings
    private List<String> compareHeaderReferences() {
        return Collections.emptyList();
    }

    //compare Header Locations List and produces differences list of strings
    private List<String> compareTransactionLocations(List<Location> previousLocations, List<Location> presentLocations) {
        //TODO
        return Collections.emptyList();
    }

    //compare Transport Legs List and produces differences list of strings
    private List<String> compareTransportLegs(List<Leg> previousLegs, List<Leg> presentLegs) {
        //TODO
        return Collections.emptyList();
    }

    //compare cargo List and produces differences list of strings
    private List<String> comparePackageDetails(List<PackageDetails> previousPackages, List<PackageDetails> presentPackages) {
        //TODO
        return Collections.emptyList();
    }

    //compare Equipment List and produces differences list of strings
    private List<String> compareEquipment(List<Equipment> previousEquipment, List<Equipment> presentEquipment) {

        Diff diff = this.javers.compareCollections(previousEquipment, presentEquipment, Equipment.class);

        if (diff.getChanges().size() > 0) {
            List<String> changes = new ArrayList<>();

            //values changes
            returnValueChanges(diff).forEach(valueChange -> {
                changes.add(valueChange.getPropertyName() + " : " + valueChange.getRight());
            });


            //Deletions
            returnDeletedChanges(diff).forEach(delete -> {
                changes.add(delete.toString());
            });

            //Additions
            returnNewObjects(diff).forEach(addition -> {
                changes.add(addition.toString());
            });
            return changes;
        }
        return Collections.emptyList();
    }


    private List<ObjectRemoved> returnDeletedChanges(Diff diff) {
        return diff.getChangesByType(ObjectRemoved.class);
    }

    private List<NewObject> returnNewObjects(Diff diff) {
        return diff.getChangesByType(NewObject.class);
    }

    private List<ValueChange> returnValueChanges(Diff diff) {
        return diff.getChangesByType(ValueChange.class);
    }
}
