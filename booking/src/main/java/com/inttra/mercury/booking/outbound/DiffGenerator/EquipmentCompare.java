package com.inttra.mercury.booking.outbound.DiffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.Javers;
import org.javers.core.diff.Diff;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class EquipmentCompare {

    private Javers javers;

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
                    changes.add(String.format("Added Type: %s Qty: %s"
                            , StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeDescription()) ? equipment.getEquipmentSizeCode().getSizeCodeDescription() : equipment.getEquipmentSizeCode().getSizeCodeValue()
                            , equipment.getCount()));
                }

            });
            return changes;
        }

        if (previousEquipment.size() != 0 && presentEquipment.size() == 0) {
            previousEquipment.forEach(equipment -> {
                if (equipment.getEquipmentSizeCode() != null) {
                    changes.add(String.format("Removed Type: %s Qty: %s"
                            , StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeDescription()) ? equipment.getEquipmentSizeCode().getSizeCodeDescription() : equipment.getEquipmentSizeCode().getSizeCodeValue()
                            , equipment.getCount()));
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
                    changes.add(valueChange.getPropertyName() + " : " + valueChange.getRight());
                });


                //Deletions
                Util.returnDeletedChanges(diff).forEach(delete -> {
                    changes.add(delete.toString());
                });

                //Additions
                Util.returnNewObjects(diff).forEach(addition -> {
                    changes.add(addition.toString());
                });

                return changes;
            }

        }


        return Collections.emptyList();
    }

}
