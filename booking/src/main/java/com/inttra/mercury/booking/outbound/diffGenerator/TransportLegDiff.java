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

    private static final String LEG_CHANGE = "Leg %s %s";
    private static final String LEG_ADD = "Leg %s %s Start Location: %s";

    private StringBuilder stringBuilder;

    //compare Transport Legs List and produces differences list of strings
    public TranslatedDiff translate(Map<Integer, Diff> diffMap, List<TransportLeg> presentLeg, int previousLegSize) {
        Set<String> newChanges = new HashSet<>();
        List<String> newAdditions = new ArrayList<>();


        diffMap.forEach((key, value) -> returnValueChanges(value).forEach(valueChange -> {
            if (testEquals.test(valueChange.getPropertyName(), "stage")
                    || testEquals.test(valueChange.getPropertyName(), "mode")
                    || testEquals.test(valueChange.getPropertyName(), "means")
                    || testEquals.test(valueChange.getPropertyName(), "vesselName")
                    || testEquals.test(valueChange.getPropertyName(), "conveyanceNumber")
                    || testEquals.test(valueChange.getPropertyName(), "lloydsCode")) {
                legChanges(key, presentLeg.get(key), newChanges, LEG_CHANGE);
            }
        }));

        if (presentLeg.size() > previousLegSize) {
            translateAdditions(presentLeg.subList(previousLegSize, presentLeg.size()), newAdditions, previousLegSize);
        }

        return returnTranslatedDiff(new ArrayList<>(newChanges), newAdditions, ArtifactType.TransportLegChanges);
    }

    private void translateAdditions(List<TransportLeg> transportLegs, List<String> newAdditions, int previousLegSize) {
        transportLegs.forEach(leg -> legAdd(previousLegSize, (Leg) leg, newAdditions, LEG_ADD));
    }

    private void legChanges(int seq, TransportLeg presentLeg, Set<String> newChanges, String message) {
        stringBuilder = new StringBuilder();
        stringBuilder.append(format(message,
                ++seq,
                presentLeg.getStage()));

        addEstimatedDepartureDate(presentLeg);
        appendString(presentLeg.getVesselName(), ", Vessel: ");
        appendString(presentLeg.getConveyanceNumber(), ", Voyage: ");

        newChanges.add(stringBuilder.toString());
    }

    private void legAdd(int seq, Leg presentLeg, List<String> newAdditions, String message) {
        stringBuilder = new StringBuilder();

        stringBuilder.append(format(message,
                ++seq,
                presentLeg.getStage(),
                presentLeg.getStartLocation().getCity()));


        addEstimatedDepartureDate(presentLeg);
        appendString(presentLeg.getEndLocation().getCity(), ", End Location: ");
        addEstimatedArrivalDate(presentLeg);
        appendString(presentLeg.getMode(), ", Mode: ");
        newAdditions.add(stringBuilder.toString());
    }

    private <T> void appendString(T property, String message) {
        if (property != null && StringUtils.isNotBlank(property.toString())) {
            stringBuilder.append(message);
            stringBuilder.append(property);
        }
    }

    private void addEstimatedDepartureDate(TransportLeg presentLeg) {
        if (presentLeg.getStartLocation() != null && presentLeg.getStartLocation().getLocationDates() != null) {
            stringBuilder.append(", ETD: ");
            stringBuilder.append(presentLeg
                    .getStartLocation()
                    .getLocationDates()
                    .stream()
                    .filter(d -> d.getType().equals(LocationDateType.EstimatedDepartureDate))
                    .map(Date::getDateValue).findFirst());
        }
    }

    private void addEstimatedArrivalDate(TransportLeg presentLeg) {
        if (presentLeg.getEndLocation() != null && presentLeg.getStartLocation().getLocationDates() != null) {
            stringBuilder.append(", ETA: ");
            stringBuilder.append(presentLeg
                    .getEndLocation()
                    .getLocationDates()
                    .stream()
                    .filter(d -> d.getType().equals(LocationDateType.EstimatedArrivalDate))
                    .map(Date::getDateValue).findFirst());
        }
    }

}
