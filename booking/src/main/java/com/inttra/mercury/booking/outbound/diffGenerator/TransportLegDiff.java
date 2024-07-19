package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportModeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.Change;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.ValueChange;

import jakarta.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType.MainCarriage;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType.OnCarriage;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType.PreCarriage;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.returnValueChanges;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.testEquals;
import static java.lang.String.format;

public class TransportLegDiff {

    private Util util;

    @Inject
    public TransportLegDiff(Util util) {
        this.util = util;
    }

    private static final String LEG = "Leg %s %s";
    private static final String STARTLOC = "Start Location: %s";
    private static final String ETD = "ETD: %s";
    private static final String ENDLOC = "End Location: %s";
    private static final String ETA = "ETA: %s";
    private static final String MODE = "Transport Mode: %s";
    private static final String VESSEL = "Vessel: %s";
    private static final String VOYAGE = "Voyage: %s";
    private List<Change> newChanges;
    private List<String> newAdditions;

    TranslatedDiff translate(List<TransportLeg> presentLegs, List<TransportLeg> previousLegs) {
        newChanges = new ArrayList<>();
        newAdditions = new ArrayList<>();

        translateCarriage(presentLegs, previousLegs, PreCarriage);
        translateCarriage(presentLegs, previousLegs, MainCarriage);
        translateCarriage(presentLegs, previousLegs, OnCarriage);

        newChanges.removeAll(Collections.singletonList(null));
        newAdditions.removeAll(Collections.singletonList(null));
        if (newChanges.size() > 0 || newAdditions.size() > 0) {
            return TranslatedDiff.builder().diffType(ArtifactType.TransportLegChanges).changes(newChanges).additions(newAdditions).build();
        }
        return null;
    }

    private void translateCarriage(List<TransportLeg> presentLegs, List<TransportLeg> previousLegs, TransportStageType stage) {
        List<TransportLeg> previousCarriage = getStages(previousLegs, stage);
        List<TransportLeg> presentCarriage = getStages(presentLegs, stage);
        if (previousCarriage.size() == 0 && presentCarriage.size() > 0) {
            for (int i = 0; i < presentCarriage.size(); i++) {
                constructAdditionMessage(i + 1, (Leg) presentCarriage.get(i));
            }
        } else {
            Map<Integer, Diff> diffMap = this.util.compare(previousCarriage, presentCarriage);
            diffMap.forEach((key, value) -> populateChanges(value, key + 1, stage));
            if (presentCarriage.size() > previousCarriage.size()) {
                List<TransportLeg> newLeg = presentCarriage
                        .subList(previousCarriage.size(), presentCarriage.size());
                for (int i = 0; i < newLeg.size(); i++) {
                    constructAdditionMessage(previousCarriage.size() + i + 1, (Leg) newLeg.get(i));
                }
            }
        }
    }

    private List<TransportLeg> getStages(List<TransportLeg> legs, TransportStageType stage) {
        return legs.stream().filter(f -> f.getStage().equals(stage)).collect(Collectors.toList());
    }

    private void populateChanges(Diff diff, int seq, TransportStageType stage) {
        List<String> changeStrings = new ArrayList<>();
        List<ValueChange> valueChanges = returnValueChanges(diff);
        if (diff.getChanges().size() > 0) {
            translateLocation(valueChanges, LocationType.PlaceOfLoad, STARTLOC, "startLocation.identifierValue", changeStrings);
            translateDateValue(valueChanges, LocationDateType.EstimatedDepartureDate, ETD, "startLocation", changeStrings);
            translateLocation(valueChanges, LocationType.PlaceOfDischarge, ENDLOC, "endLocation.identifierValue", changeStrings);
            translateDateValue(valueChanges, LocationDateType.EstimatedArrivalDate, ETA, "endLocation", changeStrings);
            valueChanges.forEach(valueChange -> translateValueChanges(valueChange, changeStrings));

            changeStrings.removeAll(Collections.singletonList(null));
            if (changeStrings.size() > 0) {
                newChanges.add(Change
                        .builder()
                        .change(format(LEG, seq, stage.getDescription())
                                .concat(" ")
                                .concat(String.join(", ", changeStrings)))
                        .build());
            }
        }
    }

    private void constructAdditionMessage(int seq, Leg leg) {
        List<String> changeStrings = new ArrayList<>();
        changeStrings.add(format(STARTLOC, leg.getStartLocation().getCity()));
        addEstimatedDepartureDate(leg, changeStrings);
        changeStrings.add(format(ENDLOC, leg.getEndLocation().getCity()));
        addEstimatedArrivalDate(leg, changeStrings);
        if (leg.getMode() != null && StringUtils.isNotBlank(leg.getMode().getDescription()))
            changeStrings.add(format(MODE, leg.getMode().getDescription()));

        if (StringUtils.isNotBlank(leg.getVesselName()))
            changeStrings.add(format(VESSEL, leg.getVesselName()));

        if (StringUtils.isNotBlank(leg.getConveyanceNumber()))
            changeStrings.add(format(VOYAGE, leg.getConveyanceNumber()));

        changeStrings.removeAll(Collections.singletonList(null));
        newAdditions.add(format(LEG, seq, leg.getStage().getDescription())
                .concat(" ")
                .concat(String.join(", ", changeStrings)));
    }

    private void translateValueChanges(ValueChange valueChange, List<String> changeStrings) {
        translateValueChanges("mode", valueChange, changeStrings, "Mode: ");
        //translateValueChanges("means", valueChange, changeStrings, "Means: ");
        translateValueChanges("vesselName", valueChange, changeStrings, "Vessel: ");
        translateValueChanges("conveyanceNumber", valueChange, changeStrings, "Voyage: ");
        //translateValueChanges("lloydsCode", valueChange, changeStrings, "Lloyd's Code: ");
    }

    private void translateValueChanges(String name, ValueChange valueChange, List<String> changeStrings, String message) {
        if (testEquals.test(valueChange.getPropertyName(), name)) {
            if (valueChange.getRight() != null) {
                if (testEquals.test(name, "mode")) {
                    changeStrings.add(message.concat(((TransportModeType) valueChange.getRight()).getDescription()));
                } else {
                    changeStrings.add(message.concat(valueChange.getRight().toString()));
                }
            }
        }
    }

    private void translateLocation(List<ValueChange> valueChanges, LocationType locationType, String template, String propertyName, List<String> changeStrings) {
        valueChanges.stream().filter(v -> testEquals.test(v.getPropertyNameWithPath(), propertyName)).findFirst().ifPresent(valueChange -> {
            if (valueChange.getAffectedObject().isPresent()) {
                if (valueChange.getAffectedObject().get() instanceof Location) {
                    Location location = (Location) valueChange.getAffectedObject().get();
                    if (location.getLocationType().equals(locationType)) {
                        changeStrings.add(format(template, location.getCity()));
                    }
                }
            }
        });
    }

    private void translateDateValue(List<ValueChange> valueChanges, LocationDateType locationDateType, String template, String locationType, List<String> changeStrings) {
        try {
            valueChanges.stream()
                    .filter(v -> testEquals.test(v.getPropertyName(), "dateValue"))
                    .filter(f -> f.getPropertyNameWithPath().contains(locationType))
                    .findFirst()
                    .ifPresent(s -> {
                        if (s.getAffectedObject().isPresent() && s.getAffectedObject().get() instanceof LocationDate) {
                            LocationDate locationDate = (LocationDate) s.getAffectedObject().get();
                            if (locationDate.getType().equals(locationDateType)) {
                                changeStrings.add(format(template, locationDate.getFormattedDate()));
                            }
                        }
                    });

        } catch (Exception ex) {
            //skip the exception
        }
    }

    private void addEstimatedDepartureDate(TransportLeg presentLeg, List<String> changeStrings) {
        if (presentLeg.getStartLocation() != null && presentLeg.getStartLocation().getLocationDates() != null) {
            presentLeg.getStartLocation()
                    .getLocationDates()
                    .stream()
                    .filter(d -> d.getType().equals(LocationDateType.EstimatedDepartureDate))
                    .map(Date::getFormattedDate).findFirst().ifPresent(s -> changeStrings.add(format(ETD, s)));
        }
    }

    private void addEstimatedArrivalDate(TransportLeg presentLeg, List<String> changeStrings) {
        if (presentLeg.getEndLocation() != null && presentLeg.getEndLocation().getLocationDates() != null) {
            presentLeg.getEndLocation()
                    .getLocationDates()
                    .stream()
                    .filter(d -> d.getType().equals(LocationDateType.EstimatedArrivalDate))
                    .map(Date::getFormattedDate).findFirst().ifPresent(s -> changeStrings.add(format(ETA, s)));
        }
    }

}
