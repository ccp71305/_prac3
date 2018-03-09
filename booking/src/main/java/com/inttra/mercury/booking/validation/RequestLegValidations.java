package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.NoArgsConstructor;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DateTimeException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.*;
import java.util.stream.Collectors;


@NoArgsConstructor
public class RequestLegValidations {
    static final String ERROR_200107 = "200107";
    static final String ERROR_200108 = "200108";
    static final String ERROR_200116 = "200116";
    static final String ERROR_200767 = "200767";
    static final String ERROR_200117 = "200117";
    static final String ERROR_215051 = "215051";
    static final String ERROR_215052 = "215052";
    static final String ERROR_215329 = "215329";

    private static final MessageSupport messages = new MessageSupport("RequestLegValidations");

    public List<ValidationError> executeRequestLegRules(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        if (contract == null || contract.calcTrasnportLegs() == null || contract.calcTrasnportLegs().isEmpty()) {
            return errors;
        }
        checkDateTypeCountPerLeg(contract, errors);
        checkTimeComponent(contract, errors);
        return errors;
    }

    private void checkDateTypeCountPerLeg(Contract contract, List<ValidationError> errors) {

        for (TransportLeg transportLeg : contract.calcTrasnportLegs()) {
            List<TransportLocation> transportLocationsPerLeg = new ArrayList<>();
            if (transportLeg.getStartLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getStartLocation());
            }
            if (transportLeg.getEndLocation() != null) {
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

    private void checkTimeComponent(Contract contract, List<ValidationError> errors) {
        for (TransportLeg transportLeg : contract.calcTrasnportLegs()) {
            if (transportLeg.getStartLocation() != null
                    && transportLeg.getStartLocation().getLocationDate() != null
                    && transportLeg.getStartLocation().getLocationDate().getDateFormat() != null
                    && transportLeg.getStartLocation().getLocationDate().getDateValue() != null) {
                if(!isValidDateTimeFormat(transportLeg.getStartLocation())) {
                    errors.add(ValidationError.builder(messages,ERROR_215052)
                            .locationDateType(transportLeg.getStartLocation().getLocationDate().getType().toString())
                            .build());
                }
            }
            if (transportLeg.getEndLocation() != null
                    && transportLeg.getEndLocation().getLocationDate() != null
                    && transportLeg.getEndLocation().getLocationDate().getDateFormat() != null
                    && transportLeg.getEndLocation().getLocationDate().getDateValue() != null) {
                if(!isValidDateTimeFormat(transportLeg.getEndLocation())) {
                    errors.add(ValidationError.builder(messages,ERROR_215052)
                            .locationDateType(transportLeg.getEndLocation().getLocationDate().getType().toString())
                            .build());
                }
            }
        }
    }

    private boolean isValidDateTimeFormat(TransportLocation transportLocation) {
        String parsedValue = null;
        String format = transportLocation.getLocationDate().getDateFormat().toString();
        String value =  transportLocation.getLocationDate().getDateValue();
        if (format == "CCYYMMDDHHMM") {
            try {
                parsedValue = LocalDateTime.parse(value, DateTimeFormatter.ofPattern("uuuuMMddHHmm")).toString();
                return true;
            } catch (DateTimeException e) {
            }
        }
        if (format == "CCYYMMDDHHMMSS") {
            try {
                parsedValue = LocalDateTime.parse(value, DateTimeFormatter.ofPattern("uuuuMMddHHmmss")).toString();
                return true;
            } catch (DateTimeException e) {
            }
        }
        if (format == "CCYYMMDD") {
            try {
                parsedValue = LocalDate.parse(value, DateTimeFormatter.ofPattern("uuuuMMdd")).toString();
                return true;
            } catch (DateTimeException e) {
            }
        }
        return parsedValue != null;
    }
}