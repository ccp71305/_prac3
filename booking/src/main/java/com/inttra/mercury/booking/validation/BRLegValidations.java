package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.NoArgsConstructor;

import java.util.*;
import java.util.stream.Collectors;


@NoArgsConstructor
public class BRLegValidations {
    static final String ERROR_200107 = "200107";
    static final String ERROR_200108 = "200108";
    static final String ERROR_200116 = "200116";
    static final String ERROR_200767 = "200767";
    static final String ERROR_200117 = "200117";
    static final String ERROR_215051 = "215051";
    static final String ERROR_215052 = "215052";
    static final String ERROR_215329 = "215329";

    private static final MessageSupport messages = new MessageSupport("BRLegValidations");

    public List<ValidationError> executeBRLegRules(Contract contract) {
        List<ValidationError> errors = new ArrayList<>();

        if (contract == null
                || contract.calcTrasnportLegs() == null
                || contract.calcTrasnportLegs().isEmpty()
                ) {
            return errors;
        }
        checkDateTypeCountPerLeg(contract, errors);
        return errors;
    }

    private void checkDateTypeCountPerLeg(Contract contract, List<ValidationError> errors) {

        for (TransportLeg transportLeg : contract.calcTrasnportLegs()) {
            List<TransportLocation> transportLocationsPerLeg = new ArrayList<>();
            if(transportLeg.getStartLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getStartLocation());
            }
            if(transportLeg.getEndLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getEndLocation());
            }

            if (getLocationDateTypeCount(transportLocationsPerLeg, LocationDateType.EstimatedArrivalDate) > 1) {
                errors.add(ValidationError.builder(messages, ERROR_215329)
                        .locationDateType(LocationDateType.EstimatedArrivalDate.toString())
                        .build());
            }

            if (getLocationDateTypeCount(transportLocationsPerLeg, LocationDateType.EstimatedDepartureDate) > 1) {
                errors.add(ValidationError.builder(messages, ERROR_215329)
                        .locationDateType(LocationDateType.EstimatedDepartureDate.toString())
                        .build());
            }
        }
    }

    private long getLocationDateTypeCount(List<TransportLocation> transportLocationsPerLeg, LocationDateType locationDateType) {
        return transportLocationsPerLeg.stream()
                .filter(p -> p.getLocationDate().getType().equals(locationDateType)).count();
    }
}