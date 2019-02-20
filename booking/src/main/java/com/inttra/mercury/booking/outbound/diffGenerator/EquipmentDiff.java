package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.Javers;
import org.javers.core.diff.Diff;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;


public class EquipmentCompare {

    private Javers javers;

    private static final String COUNT_ADDED = "Added Qty: %s Type: %s";
    private static final String COUNT_REMOVED = "Removed Qty: %s Type: %s ";
    private static final String COUNT_CHANGED = "Changed Qty: %s Type: %s ";

    @Inject
    public EquipmentCompare(Javers javers) {
        this.javers = javers;
    }

    //compare Equipment List and produces differences list of strings
    public List<String> compareEquipment(List<Equipment> previousEquipment, List<Equipment> presentEquipment) {
        List<String> changes = new ArrayList<>();

        if (previousEquipment.size() == 0 && presentEquipment.size() != 0) {
            presentEquipment.forEach(equipment -> {
                if (equipment.getEquipmentSizeCode() != null) {
                    returnCountChanges(equipment, changes, COUNT_ADDED);
                }
            });
            return changes;
        }

        if (previousEquipment.size() != 0 && presentEquipment.size() == 0) {
            previousEquipment.forEach(equipment -> {
                if (equipment.getEquipmentSizeCode() != null) {
                    returnCountChanges(equipment, changes, COUNT_REMOVED);
                }
            });
            return changes;
        }


        int iteration = presentEquipment.size() > previousEquipment.size() ? previousEquipment.size() : presentEquipment.size();
        for (int i = 0; i < iteration; i++) {
            Diff diff = this.javers.compare(previousEquipment.get(i), presentEquipment.get(i));
            if (diff.getChanges().size() > 0) {
                //values changes
                Util.returnValueChanges(diff).forEach(valueChange -> {
                    if(valueChange.getAffectedLocalId().equals("count")){

                    }
                    //changes.add(valueChange.getPropertyName() + " : " + valueChange.getRight());
                });


                return changes;
            }

        }


        return changes;
    }

    private void returnCountChanges(Equipment equipment, List<String> changes, String message) {
        changes.add(String.format(message
                , equipment.getCount()
                , StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeDescription()) ? equipment.getEquipmentSizeCode().getSizeCodeDescription() : equipment.getEquipmentSizeCode().getSizeCodeValue()));

    }

}
