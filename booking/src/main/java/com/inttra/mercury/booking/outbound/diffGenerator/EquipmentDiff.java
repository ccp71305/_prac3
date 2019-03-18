package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.AirFlow;
import com.inttra.mercury.booking.model.Common.Artifacts.Equipment;
import com.inttra.mercury.booking.model.Common.Artifacts.ReeferHandling;
import com.inttra.mercury.booking.model.Common.Artifacts.Temperature;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Atmosphere;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.Change;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ChangeType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.SubChanges;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ValueChange;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import static com.inttra.mercury.booking.outbound.diffGenerator.Util.returnNewObjects;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.returnValueChanges;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.testEquals;


public class EquipmentDiff {

    private static final String COUNT = "count";
    private static final String ADDED = "Added";
    private static final String REMOVED = "Removed";
    private static final String SIZECODEVALUE = "sizeCodeValue";
    private static final String COUNT_Message = "QTY: %s Description: %s";

    private List<Change> newChanges;
    private List<String> newAdditions;
    private List<String> reeferChanges;

    //produces differences list of strings
    public TranslatedDiff translate(Map<Integer, Diff> diffMap, List<Equipment> presentEquipment, int previousEquipSize) {
        newChanges = new ArrayList<>();
        newAdditions = new ArrayList<>();

        diffMap.forEach((key, value) -> populateChanges(value, key, presentEquipment));

        if (presentEquipment.size() > previousEquipSize) {
            presentEquipment
                    .subList(previousEquipSize, presentEquipment.size())
                    .forEach(anEquipment ->
                            newAdditions.add(countChanges(anEquipment)));
        }
        newChanges.removeAll(Collections.singletonList(null));
        newAdditions.removeAll(Collections.singletonList(null));
        if (newChanges.size() > 0 || newAdditions.size() > 0) {
            return TranslatedDiff.builder().diffType(ArtifactType.EquipmentChanges).changes(newChanges).additions(newAdditions).build();
        }
        return  null;
    }

    private void populateChanges(Diff diff, int seq, List<Equipment> presentEquipment) {
        Change change = new Change();
        String changeString = "";
        reeferChanges = new ArrayList<>();
        Equipment equipment = presentEquipment.get(seq);
        List<ValueChange> valueChanges = returnValueChanges(diff);
        List<NewObject> newObjects = returnNewObjects(diff);

        if (valueChanges.stream().anyMatch(c -> testEquals.test(c.getPropertyName(), COUNT)
                || testEquals.test(c.getPropertyName(), SIZECODEVALUE))) {
            changeString = countChanges(equipment);
        }

        valueChanges.forEach(valueChange -> {
            reeferTemperatureChange(valueChange);
            reeferValueChanges(valueChange);
        });

        newObjects.forEach(newObject -> {
            reeferTemperatureAdditions(newObject);
            reeferHandlingAdditions(newObject);
        });

        if (StringUtils.isBlank(changeString) && reeferChanges.size() > 0) {
            changeString = countChanges(equipment);
        }
        reeferChanges.removeAll(Collections.singletonList(null));
        if (reeferChanges.size() > 0) {
            change.setSubChanges(Collections.singletonList(SubChanges.builder().changeType(ChangeType.Reefer).changes(reeferChanges).build()));
        }
        if (StringUtils.isNotBlank(changeString)) {
            change.setChange(changeString);
            newChanges.add(change);
        }
    }

    private String countChanges(Equipment equipment) {
        return String.format(COUNT_Message
                , equipment.getCount()
                , StringUtils.isNotBlank(equipment.getEquipmentSizeCode().getSizeCodeDescription()) ?
                        equipment.getEquipmentSizeCode().getSizeCodeDescription() :
                        equipment.getEquipmentSizeCode().getSizeCodeValue());
    }

    private void reeferTemperatureChange(ValueChange valueChange) {

        if (valueChange.getAffectedObject().isPresent()) {
            if (valueChange.getAffectedObject().get() instanceof Temperature) {
                Temperature temperature = (Temperature) valueChange.getAffectedObject().get();
                buildValue("Temperature : ", temperature.getType().getDescription(), temperature.getValue());
            }

            if (valueChange.getAffectedObject().get() instanceof AirFlow) {
                AirFlow airFlow = (AirFlow) valueChange.getAffectedObject().get();
                buildValue("AirFlow : ", airFlow.getType().name(), airFlow.getValue().toString());
            }

            if (StringUtils.isNotBlank(valueChange.getPropertyName())
                    && testEquals.test(valueChange.getPropertyName(), "settingValue")
                    && valueChange.getAffectedObject().get() instanceof Atmosphere) {
                Atmosphere atmosphere = (Atmosphere) valueChange.getAffectedObject().get();
                switch (atmosphere.getGasType()) {
                    case CARBON_DIOXIDE:
                        buildValue("CARBON DIOXIDE : ", atmosphere.getAtmosphereSettingType().getDescription(), atmosphere.getSettingValue());
                        break;
                    case NITROGEN:
                        buildValue("NITROGEN : ", atmosphere.getAtmosphereSettingType().getDescription(), atmosphere.getSettingValue());
                        break;
                    case OXYGEN:
                        buildValue("OXYGEN : ", atmosphere.getAtmosphereSettingType().getDescription(), atmosphere.getSettingValue());
                        break;
                    case HUMIDITY:
                        buildValue("HUMIDITY : ", atmosphere.getAtmosphereSettingType().getDescription(), atmosphere.getSettingValue());
                        break;
                }
            }

        }
    }

    private void buildValue(String message, String type, String value) {
        String stringBuilder = message + value + " " + type;
        reeferChanges.add(stringBuilder);
    }

    private void reeferValueChanges(ValueChange valueChange) {
        checkReeferValue(valueChange, "nonActiveReefer", "Non Active Reefer ", true);
        checkReeferValue(valueChange, "comments", "Comments : ", false);
        checkReeferValue(valueChange, "equipmentControlledAtmosphere", "Equipment Controlled Atmosphere ", true);
        checkReeferValue(valueChange, "superFreezerService", "Super Freezer Service ", true);
        checkReeferValue(valueChange, "genSetRequired", "Gen Set Required ", true);
        checkReeferValue(valueChange, "humidity", "Humidity ", true);
        checkReeferValue(valueChange, "numberOfUSDProbesForIctService", "Number Of USD Probes For Ict Service : ", false);
        checkReeferValue(valueChange, "inTransitColdSterilization", "In Transit Cold Sterilization ", true);
        checkReeferValue(valueChange, "numberOfTemperatureProbesRequested", "Number Of Temperature Probes Requested : ", false);
        checkReeferValue(valueChange, "temperatureVariance", "Temperature Variance : ", false);
        checkReeferValue(valueChange, "ventClosed", "Vent Closed ", true);
        checkReeferValue(valueChange, "ventOpened", "Vent Opened ", true);
    }

    private void checkReeferValue(ValueChange valueChange, String propertyName, String message, boolean isBoolean) {
        if (testEquals.test(valueChange.getPropertyName(), propertyName)) {
            if (isBoolean) {
                if ((boolean) valueChange.getRight()) {
                    reeferChanges.add(message.concat(ADDED));
                } else {
                    reeferChanges.add(message.concat(REMOVED));
                }
            } else {
                reeferChanges.add(message.concat(valueChange.getRight().toString()));
            }
        }
    }

    private void reeferTemperatureAdditions(NewObject newObject) {
        if (newObject.getAffectedObject().isPresent()) {
            if (newObject.getAffectedObject().get() instanceof Temperature) {
                Temperature temperature = (Temperature) newObject.getAffectedObject().get();
                buildValue("Temperature : ", temperature.getType().getDescription(), temperature.getValue());
            }
        }
    }

    private void reeferHandlingAdditions(NewObject newObject) {
        if (newObject.getAffectedObject().isPresent()) {
            if (newObject.getAffectedObject().get() instanceof ReeferHandling) {
                ReeferHandling reeferHandling = (ReeferHandling) newObject.getAffectedObject().get();

                addReeferDataValue("Comments : ", reeferHandling.getComments());
                addReeferDataValue("Equipment Controlled Atmosphere ", reeferHandling.isEquipmentControlledAtmosphere());
                addReeferDataValue("Super Freezer Service ", reeferHandling.isSuperFreezerService());
                addReeferDataValue("Gen Set Required ", reeferHandling.isGenSetRequired());
                addReeferDataValue("Humidity ", reeferHandling.isHumidity());
                addReeferDataValue("Number Of USD Probes For Ict Service: ", reeferHandling.getNumberOfUSDProbesForIctService());
                addReeferDataValue("In Transit Cold Sterilization ", reeferHandling.isInTransitColdSterilization());
                addReeferDataValue("Number Of Temperature Probes Requested : ", reeferHandling.getNumberOfTemperatureProbesRequested());
                addReeferDataValue("Temperature Variance : ", reeferHandling.getTemperatureVariance());
                addReeferDataValue("Vent Opened ", reeferHandling.isVentOpened());
                addReeferDataValue("Vent Closed ", reeferHandling.isVentClosed());
            }
        }
    }


    private void addReeferDataValue(String message, Object object) {
        if (object != null && StringUtils.isNotBlank(object.toString())) {
            try {
                if ((boolean) object) {
                    reeferChanges.add(message.concat(ADDED));
                }
            } catch (Exception ex) {
                reeferChanges.add(message.concat(object.toString()));
            }
        }
    }
}
