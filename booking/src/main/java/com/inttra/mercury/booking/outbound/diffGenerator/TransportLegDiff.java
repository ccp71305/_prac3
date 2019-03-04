package com.inttra.mercury.booking.outbound.diffGenerator;

import com.inttra.mercury.booking.model.Common.Artifacts.Date;
import com.inttra.mercury.booking.model.Common.Artifacts.Leg;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.ArtifactType;
import com.inttra.mercury.booking.outbound.diffGenerator.model.TranslatedDiff;
import org.apache.commons.lang3.StringUtils;
import org.javers.core.diff.Diff;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.inttra.mercury.booking.outbound.diffGenerator.Util.returnTranslatedDiff;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.returnValueChanges;
import static com.inttra.mercury.booking.outbound.diffGenerator.Util.testEquals;
import static java.lang.String.format;

public class TransportLegDiff {

    private static final String LEG_CHANGE = "Leg %s $s ETD: %s";
    private static final String LEG_ADD = "Leg %s %s Start Location: %s, ETD: %s, End Location: %s, ETA: %s, Mode: %s";

    private StringBuilder stringBuilder;

    //compare Transport Legs List and produces differences list of strings
    public TranslatedDiff translate(Map<Integer, Diff> diffMap, List<TransportLeg> presentLeg, int previousLegSize) {
        Set<String> newChanges = new HashSet<>();
        List<String> newAdditions = new ArrayList<>();


        diffMap.forEach((key, value) -> returnValueChanges(value).forEach(valueChange -> {
            if (testEquals.test(valueChange.getPropertyName(), "stage")
                    || testEquals.test(valueChange.getPropertyName(), "stage")
                    || testEquals.test(valueChange.getPropertyName(), "mode")
                    || testEquals.test(valueChange.getPropertyName(), "means")
                    || testEquals.test(valueChange.getPropertyName(), "vesselName")
                    || testEquals.test(valueChange.getPropertyName(), "conveyanceNumber")
                    || testEquals.test(valueChange.getPropertyName(), "lloydsCode")) {
                legChanges(presentLeg.get(key), newChanges, LEG_CHANGE);
            }
        }));

        if (presentLeg.size() > previousLegSize) {
            translateAdditions(presentLeg.subList(previousLegSize, presentLeg.size()), newAdditions);
        }

        return returnTranslatedDiff(new ArrayList<>(newChanges), newAdditions, ArtifactType.EquipmentChanges);
    }

    private void translateAdditions(List<TransportLeg> transportLegs, List<String> newAdditions) {
        transportLegs.forEach(leg -> legAdd((Leg) leg, newAdditions, LEG_ADD));
    }

    private void legChanges(TransportLeg presentLeg, Set<String> newChanges, String message) {
        stringBuilder = new StringBuilder();
        stringBuilder.append(format(message,
                presentLeg.getSequenceNumber(),
                presentLeg.getStage().getDescription(),
                getDateValue(presentLeg, LocationDateType.EstimatedDepartureDate)));

        appendString(presentLeg.getVesselName(), ", Vessel: ");
        appendString(presentLeg.getConveyanceNumber(), ", Voyage: ");

        newChanges.add(stringBuilder.toString());
    }

    private void legAdd(Leg presentLeg, List<String> newAdditions, String message) {

        newAdditions.add(format(message,
                presentLeg.getSequenceNumber(),
                presentLeg.getStage().getDescription(),
                presentLeg.getStartLocation().getCity(),
                getDateValue(presentLeg, LocationDateType.EstimatedDepartureDate),
                presentLeg.getEndLocation().getCity(),
                getDateValue(presentLeg, LocationDateType.EstimatedArrivalDate),
                presentLeg.getMode().getDescription()));
    }

    private void appendString(String property, String message) {
        if (StringUtils.isNotBlank(property)) {
            stringBuilder.append(message);
            stringBuilder.append(property);
        }
    }

    private String getDateValue(TransportLeg presentLeg, LocationDateType dateType) {
        return presentLeg
                .getStartLocation()
                .getLocationDates()
                .stream()
                .filter(d -> d.getType().equals(dateType))
                .findAny()
                .map(Date::getDateValue)
                .toString();
    }

}
