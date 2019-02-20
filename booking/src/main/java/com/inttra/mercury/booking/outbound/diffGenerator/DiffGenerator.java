package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Contract;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.diff.Diff;

import javax.inject.Inject;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@Data
@Slf4j
public class DiffGenerator {

    public static final String EQUIPMENT_CHANGES = "EQUIPMENT_CHANGES";

    private EquipmentDiff equipmentDiff;
    private HeaderPartiesCompare headerPartiesCompare;
    private HeaderReferencesDiff headerReferencesDiff;
    private PackageDetailsCompare packageDetailsCompare;
    private TransactionLocationsCompare transactionLocationsCompare;
    private TransportLegCompare transportLegCompare;
    private OtherAttributesDiff otherAttributesDiff;
    private Util util;

    @Inject
    public DiffGenerator(EquipmentDiff equipmentDiff,
                         HeaderPartiesCompare headerPartiesCompare,
                         HeaderReferencesDiff headerReferencesDiff,
                         PackageDetailsCompare packageDetailsCompare,
                         TransactionLocationsCompare transactionLocationsCompare,
                         TransportLegCompare transportLegCompare,
                         OtherAttributesDiff otherAttributesDiff,
                         Util util) {
        this.equipmentDiff = equipmentDiff;
        this.headerPartiesCompare = headerPartiesCompare;
        this.headerReferencesDiff = headerReferencesDiff;
        this.packageDetailsCompare = packageDetailsCompare;
        this.transactionLocationsCompare = transactionLocationsCompare;
        this.transportLegCompare = transportLegCompare;
        this.otherAttributesDiff = otherAttributesDiff;
        this.util = util;
    }

    public MultivaluedHashMap<String, String> generateDiff(Booking booking) {
        MultivaluedHashMap<String, String> changesDetected = new MultivaluedHashMap<>();

        if (booking.getDetails().size() > 1) {
            Contract inContract = booking.getDetails().get(booking.getDetails().size() - 1).getPayload();
            Contract previousContract = booking.getDetails().get(booking.getDetails().size() - 2).getPayload();

            //compare Equipment
            changesDetected.put(EQUIPMENT_CHANGES, compareEquipment(previousContract.calcEquipment(), inContract.calcEquipment()));
        }
        return changesDetected;
    }

    private List<String> compareEquipment(List<Equipment> previousEquipment, List<Equipment> presentEquipment) {
        Map<String, List<String>> changes = new HashMap<>();

        int iteration = presentEquipment.size() > previousEquipment.size() ? previousEquipment.size() : presentEquipment.size();
        for (int i = 0; i < iteration; i++) {
            Diff diff = this.util.compare(previousEquipment.get(i), presentEquipment.get(i));
            if (diff.getChanges().size() > 0) {
                equipmentDiff.translate(diff, presentEquipment.get(i), changes);
            }
        }
        return getListOfChanges(changes);
    }

    private List<String> getListOfChanges(Map<String, List<String>> changes) {
        List<String> diffStrings = new ArrayList<>();

        changes.keySet().forEach(key -> {
            diffStrings.add(key);
            diffStrings.addAll(changes.get(key));
            diffStrings.add(" ");
        });
        return diffStrings;
    }
}
