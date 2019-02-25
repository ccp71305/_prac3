package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ChangeType;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.diff.Diff;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class EquipmentDiff {

    private static final String ADDED = "Added";
    private static final String CHANGES = "Changes";

    private static final String COUNT = "QTY: %s Description: %s";

    //compare Equipment List and produces differences list of strings
    public void translate(Diff diff, Equipment newEquipment, Map<ChangeType, List<String>> changes) {
        List<String> newChanges = getList(changes, ChangeType.Changes);
        List<String> newAdditions = getList(changes, ChangeType.Additions);

        Util.returnValueChanges(diff).forEach(valueChange -> {
            if (valueChange.getPropertyName().equalsIgnoreCase("count")) {
                countChanges(newEquipment, newChanges, COUNT);
            }
        });

        changes.put(ChangeType.Additions, newAdditions);
        changes.put(ChangeType.Changes, newChanges);
    }

    public void translateAdditions(List<Equipment> equipment, Map<ChangeType, List<String>> changes) {
        List<String> newAdditions = getList(changes, ChangeType.Additions);
        for (int i = 0; i < equipment.size() ; i++) {
            countChanges(equipment.get(i), newAdditions, COUNT);
        }

        changes.put(ChangeType.Additions, newAdditions);
    }

    private List<String> getList(Map<ChangeType, List<String>> changes, ChangeType type) {
        if (changes.containsKey(type)) {
            return changes.get(type);
        } else {
            return new ArrayList<>();
        }
    }


    private void countChanges(Equipment equipment, List<String> changes, String message) {
        changes.add(String.format(message
                , equipment.getCount()
                , StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeDescription()) ? equipment.getEquipmentSizeCode().getSizeCodeDescription() : equipment.getEquipmentSizeCode().getSizeCodeValue()));

    }


}
