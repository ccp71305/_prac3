package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ChangeType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ValueChange;
import org.javers.core.metamodel.object.ValueObjectId;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.inttra.mercury.booking.outbound.diffGenerator.Util.*;


public class EquipmentDiff {

    private static final String COUNT = "count";
    private static final String SIZECODEVALUE = "sizeCodeValue";
    private static final String SIZECODEDESCRIPTION = "sizeCodeDescription";
    private static final String COUNT_Message = "QTY: %s Description: %s";

    private Set<String> newChanges;
    private Set<String> newAdditions;
    private List<String> reeferChanges;
    private StringBuilder stringBuilder;

    //produces differences list of strings
    public TranslatedDiff translate(Map<Integer, Diff> diffMap, List<Equipment> presentEquipment, int previousEquipSize) {
        newChanges = new HashSet<>();
        newAdditions = new HashSet<>();
        reeferChanges = new ArrayList<>();

        diffMap.forEach((key, value) -> {
                    returnValueChanges(value).forEach(valueChange -> {
                        getCountChanges(valueChange, key, presentEquipment);
                        reeferValueChanges(valueChange);
                        reeferTemperatureChange(valueChange, key, presentEquipment);
                    });

                    returnNewObjects(value).forEach(newObject -> {
                        reeferTemperatureAdditions(newObject, key, presentEquipment);
                        reeferHandlingAdditions(newObject, key, presentEquipment);
                    });
                }
        );

        if (presentEquipment.size() > previousEquipSize) {
            translateAdditions(presentEquipment.subList(previousEquipSize, presentEquipment.size()));
        }

        Map<ChangeType, List<String>> changes = new HashMap<>();
        addListToChanges(ChangeType.Additions, new ArrayList<>(newAdditions), changes);
        addListToChanges(ChangeType.Changes, new ArrayList<>(newChanges), changes);
        addListToChanges(ChangeType.Reefer, new ArrayList<>(reeferChanges), changes);

        if (changes.size() > 0) {
            return TranslatedDiff.builder().diffType(ArtifactType.EquipmentChanges).changes(changes).build();
        }
        return null;
    }

    private void translateAdditions(List<Equipment> equipment) {
        equipment.forEach(anEquipment -> countChanges(anEquipment, newAdditions, COUNT_Message));
    }

    private void countChanges(Equipment equipment, Set<String> newChanges, String message) {
        newChanges.add(String.format(message
                , equipment.getCount()
                , StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeDescription()) ? equipment.getEquipmentSizeCode().getSizeCodeDescription() : equipment.getEquipmentSizeCode().getSizeCodeValue()));
    }

    private void getCountChanges(ValueChange valueChange, int key, List<Equipment> presentEquipment) {
        if (testEquals.test(valueChange.getPropertyName(), COUNT)
                || testEquals.test(valueChange.getPropertyName(), SIZECODEVALUE)
                || testEquals.test(valueChange.getPropertyName(), SIZECODEDESCRIPTION)) {
            countChanges(presentEquipment.get(key), newChanges, COUNT_Message);
        }
    }

    private void reeferTemperatureAdditions(NewObject newObject, int key, List<Equipment> presentEquipment) {
        if (((ValueObjectId) newObject.getAffectedGlobalId()).getFragment().equalsIgnoreCase("temperature")) {
            temperatureValue(key, presentEquipment);
        }
    }

    private void reeferTemperatureChange(ValueChange valueChange, int key, List<Equipment> presentEquipment) {
        if (valueChange.getAffectedObject().isPresent()) {
            if(valueChange.getAffectedObject().get() instanceof  Temperature)
            temperatureValue(key, presentEquipment);
        }
    }

    private void temperatureValue(int key, List<Equipment> presentEquipment) {
        Temperature temperature = presentEquipment.get(key).getTemperature();
        stringBuilder = new StringBuilder();
        stringBuilder.append("Temperature: ");
        stringBuilder.append(temperature.getValue());
        stringBuilder.append(" ");
        stringBuilder.append(temperature.getType());
        reeferChanges.add(stringBuilder.toString());
    }

    private void reeferHandlingAdditions(NewObject newObject, int key, List<Equipment> presentEquipment) {
        if (((ValueObjectId) newObject.getAffectedGlobalId()).getFragment().equalsIgnoreCase("reeferHandling")) {
            ReeferHandling reeferHandling = presentEquipment.get(key).getReeferHandling();

            addReeferDataValue("Comments: ", reeferHandling.getComments());
            addReeferDataValue("Equipment Controlled Atmosphere: ", reeferHandling.isEquipmentControlledAtmosphere());
            addReeferDataValue("Super Freezer Service: ", reeferHandling.isSuperFreezerService());
            addReeferDataValue("GenSet Required: ", reeferHandling.isGenSetRequired());
            addReeferDataValue("Humidity: ", reeferHandling.isHumidity());
            addReeferDataValue("Number Of USD Probes For Ict Service: ", reeferHandling.getNumberOfUSDProbesForIctService().toString());
            addReeferDataValue("In Transit Cold Sterilization: ", reeferHandling.isInTransitColdSterilization());
            addReeferDataValue("Number Of Temperature Probes Requested: ", reeferHandling.getNumberOfTemperatureProbesRequested().toString());
            addReeferDataValue("Temperature Variance: ", reeferHandling.getTemperatureVariance());
            addReeferDataValue("Vent Opened: ", reeferHandling.isVentOpened());
            addReeferDataValue("Vent Closed: ", reeferHandling.isVentClosed());
        }
    }

    private <T> void addReeferDataValue(String message, T object) {
        if (object != null && (StringUtils.isNotBlank(object.toString()) || testEquals.test(object.toString(), "true"))) {
            stringBuilder = new StringBuilder();
            stringBuilder.append(message);
            stringBuilder.append(object);
            reeferChanges.add(stringBuilder.toString());
        }
    }

    private void reeferValueChanges(ValueChange valueChange) {
        checkReeferValue(valueChange, "nonActiveReefer", "Non Active Reefer: ");
        checkReeferValue(valueChange, "comments", "Comments: ");
        checkReeferValue(valueChange, "equipmentControlledAtmosphere", "Equipment Controlled Atmosphere: ");
        checkReeferValue(valueChange, "superFreezerService", "Super Freezer Service: ");
        checkReeferValue(valueChange, "genSetRequired", "Gen Set Required: ");
        checkReeferValue(valueChange, "humidity", "Humidity: ");
        checkReeferValue(valueChange, "numberOfUSDProbesForIctService", "Number Of USD Probes For Ict Service: ");
        checkReeferValue(valueChange, "inTransitColdSterilization", "In Transit Cold Sterilization: ");
        checkReeferValue(valueChange, "numberOfTemperatureProbesRequested", "Number Of Temperature Probes Requested: ");
        checkReeferValue(valueChange, "temperatureVariance", "Temperature Variance: ");
        checkReeferValue(valueChange, "ventClosed", "Vent Closed: ");
        checkReeferValue(valueChange, "ventOpened", "Vent Opened ");
    }

    private void checkReeferValue(ValueChange valueChange, String propertyName, String message) {
        if (testEquals.test(valueChange.getPropertyName(), propertyName)) {
            reeferChanges.add(message.concat(valueChange.getRight().toString()));
        }
    }


}
