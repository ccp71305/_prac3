package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ChangeType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.javers.core.diff.Diff;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@NoArgsConstructor
@Data
@Slf4j
public class DiffGenerator {

    public static final String EQUIPMENT_CHANGES = "EQUIPMENT_CHANGES";

    private EquipmentDiff equipmentDiff;
    private HeaderPartiesDiff headerPartiesDiff;
    private HeaderReferencesDiff headerReferencesDiff;
    private PackageDetailsDiff packageDetailsDiff;
    private TransactionLocationsDiff transactionLocationsDiff;
    private TransportLegDiff transportLegDiff;
    private OtherAttributesDiff otherAttributesDiff;
    private Util util;

    @Inject
    public DiffGenerator(EquipmentDiff equipmentDiff,
                         HeaderPartiesDiff headerPartiesDiff,
                         HeaderReferencesDiff headerReferencesDiff,
                         PackageDetailsDiff packageDetailsDiff,
                         TransactionLocationsDiff transactionLocationsDiff,
                         TransportLegDiff transportLegDiff,
                         OtherAttributesDiff otherAttributesDiff,
                         Util util) {
        this.equipmentDiff = equipmentDiff;
        this.headerPartiesDiff = headerPartiesDiff;
        this.headerReferencesDiff = headerReferencesDiff;
        this.packageDetailsDiff = packageDetailsDiff;
        this.transactionLocationsDiff = transactionLocationsDiff;
        this.transportLegDiff = transportLegDiff;
        this.otherAttributesDiff = otherAttributesDiff;
        this.util = util;
    }

    public List<TranslatedDiff> generateDiff(Booking booking) {

        List<TranslatedDiff> changesDetected = new ArrayList<>();

        if (booking.getDetails().size() > 1) {
            Contract inContract = booking.getDetails().get(booking.getDetails().size() - 1).getPayload();
            Contract previousContract = booking.getDetails().get(booking.getDetails().size() - 2).getPayload();

            //compare Equipment
            changesDetected.add(compareEquipment(previousContract.calcEquipment(), inContract.calcEquipment()));
        }
        changesDetected.removeAll(Collections.singletonList(null));
        return changesDetected;
    }

    private TranslatedDiff compareEquipment(List<Equipment> previousEquipment, List<Equipment> presentEquipment) {
        Map<ChangeType, List<String>> changes = new HashMap<>();

        int iteration = presentEquipment.size() > previousEquipment.size() ? previousEquipment.size() : presentEquipment.size();
        for (int i = 0; i < iteration; i++) {
            Diff diff = this.util.compare(previousEquipment.get(i), presentEquipment.get(i));
            if (diff.getChanges().size() > 0) {
                equipmentDiff.translate(diff, presentEquipment.get(i), changes);
            }
        }

        //all new additions
        if (iteration == previousEquipment.size() && previousEquipment.size() != presentEquipment.size()) {
            equipmentDiff.translateAdditions(presentEquipment.subList(iteration, previousEquipment.size() - 1), changes);
        }

        Map<ChangeType, List<String>> finalChanges = new HashMap<>();
        finalChanges.putAll(changes);
        finalChanges.forEach((key, value) -> {
            if (value == null || value.size() == 0) {
                changes.remove(key);
            }
        });

        if (changes.size() > 0) {
            return TranslatedDiff.builder().diffType(ArtifactType.EquipmentChanges).changes(changes).build();
        } else {
            return null;
        }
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
