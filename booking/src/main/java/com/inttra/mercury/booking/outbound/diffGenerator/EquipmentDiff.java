package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ChangeType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.diff.Diff;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class EquipmentDiff {

    private static final String ADDED = "Added";
    private static final String CHANGES = "Changes";

    private static final String COUNT = "QTY: %s Description: %s";

    //compare Equipment List and produces differences list of strings
    public TranslatedDiff translate(Map<Integer, Diff> diffMap, List<Equipment> presentEquipment, int previousEquipSize){
        List<String> newChanges =  new ArrayList<>();
        List<String> newAdditions = new ArrayList<>();

        diffMap.forEach((key, value) -> Util.returnValueChanges(value).forEach(valueChange -> {
            if (valueChange.getPropertyName().equalsIgnoreCase("count")) {
                countChanges(presentEquipment.get(key), newChanges, COUNT);
            }
        }));

        if(presentEquipment.size() > previousEquipSize){
            translateAdditions(presentEquipment.subList(previousEquipSize, presentEquipment.size()), newAdditions);
        }

        if(newChanges.size() > 0 || newAdditions.size() >0){
            Map<ChangeType, List<String>> changes = new HashMap<>();
             if(newChanges.size() >0){
                 changes.put(ChangeType.Changes, newChanges);
             }

            if(newAdditions.size() >0){
                changes.put(ChangeType.Additions, newAdditions);
            }
            return TranslatedDiff.builder().diffType(ArtifactType.EquipmentChanges).changes(changes).build();
        }

        return  null;

    }

    public void translateAdditions(List<Equipment> equipment, List<String> newAdditions) {
        for (Equipment anEquipment : equipment) {
            countChanges(anEquipment, newAdditions, COUNT);
        }
    }

    private void countChanges(Equipment equipment, List<String> changes, String message) {
        changes.add(String.format(message
                , equipment.getCount()
                , StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeDescription()) ? equipment.getEquipmentSizeCode().getSizeCodeDescription() : equipment.getEquipmentSizeCode().getSizeCodeValue()));

    }


}
