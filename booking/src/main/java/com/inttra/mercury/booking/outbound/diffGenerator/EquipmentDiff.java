package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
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
    public void translate(Diff diff, Equipment newEquipment, Map<String, List<String>> changes) {
        List<String> newChanges = getList(changes, ADDED);
        List<String> newAdditions = getList(changes, CHANGES);

        Util.returnValueChanges(diff).forEach(valueChange -> {

            if (valueChange.getAffectedLocalId().equals("count")) {
                countChanges(newEquipment, newChanges, COUNT);
            }
        });

        Util.returnNewObjects(diff).forEach(newObject ->{
            if (newObject.getAffectedLocalId().equals("count")) {
                countChanges(newEquipment, newAdditions, COUNT);
            }
        });

        changes.put(ADDED,newAdditions);
        changes.put(CHANGES,newChanges);
    }

    private List<String> getList(Map<String, List<String>> changes, String type) {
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
