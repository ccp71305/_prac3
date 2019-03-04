package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.diff.Diff;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class EquipmentDiff {

    private static final String COUNT = "count";
    private static final String COUNT_Message = "QTY: %s Description: %s";

    //produces differences list of strings
    public TranslatedDiff translate(Map<Integer, Diff> diffMap, List<Equipment> presentEquipment, int previousEquipSize) {
        List<String> newChanges = new ArrayList<>();
        List<String> newAdditions = new ArrayList<>();

        diffMap.forEach((key, value) -> Util.returnValueChanges(value).forEach(valueChange -> {
            if (Util.testEquals.test(valueChange.getPropertyName(), COUNT)) {
                countChanges(presentEquipment.get(key), newChanges, COUNT_Message);
            }
        }));

        if (presentEquipment.size() > previousEquipSize) {
            translateAdditions(presentEquipment.subList(previousEquipSize, presentEquipment.size()), newAdditions);
        }

        return  Util.returnTranslatedDiff(newChanges, newAdditions, ArtifactType.EquipmentChanges);
    }

    private void translateAdditions(List<Equipment> equipment, List<String> newAdditions) {
        for (Equipment anEquipment : equipment) {
            countChanges(anEquipment, newAdditions, COUNT_Message);
        }
    }

    private void countChanges(Equipment equipment, List<String> newChanges, String message) {
        newChanges.add(String.format(message
                , equipment.getCount()
                , StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeDescription()) ? equipment.getEquipmentSizeCode().getSizeCodeDescription() : equipment.getEquipmentSizeCode().getSizeCodeValue()));
    }


}
