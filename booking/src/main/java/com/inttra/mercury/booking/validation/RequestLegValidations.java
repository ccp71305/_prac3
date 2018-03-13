package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.NoArgsConstructor;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;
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
        executeAllRulesPerLeg(contract,errors);
        return errors;
    }

    private void executeAllRulesPerLeg(Contract contract, List<ValidationError> errors) {
        for (TransportLeg transportLeg : contract.calcTrasnportLegs()) {
            List<TransportLocation> transportLocationsPerLeg = new ArrayList<>();
            if (transportLeg.getStartLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getStartLocation());
            }
            if (transportLeg.getEndLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getEndLocation());
            }

            checkDateTypeCountPerLeg(transportLocationsPerLeg,errors);
            checkTimeComponent(transportLocationsPerLeg,transportLeg.getStage(),transportLeg.getSequenceNumber(),errors);
            checkDateAndPortRules(transportLocationsPerLeg,transportLeg.getStage(),errors);
        }
    }

    private void checkDateTypeCountPerLeg(List<TransportLocation> transportLocationsPerLeg, List<ValidationError> errors) {

            if (getLocationDateTypeCount(transportLocationsPerLeg, LocationDateType.EstimatedArrivalDate) > 1) {
                errors.add(ValidationError.builder(messages, ERROR_215329)
                        .locationDateType(LocationDateType.EstimatedArrivalDate.getDescription())
                        .build());
            }

            if (getLocationDateTypeCount(transportLocationsPerLeg, LocationDateType.EstimatedDepartureDate) > 1) {
                errors.add(ValidationError.builder(messages, ERROR_215329)
                        .locationDateType(LocationDateType.EstimatedDepartureDate.getDescription())
                        .build());
            }
    }

    private void checkTimeComponent(List<TransportLocation> transportLocationsPerLeg,TransportStageType stageType, String sequenceNumber, List<ValidationError> errors) {
            LocationType locationType = null;
            LocationDate locationDate = null;
            LocationDateType locationDateType = null;
            DateFormat locationDateFormat = null;
            String locationDateValue = null;

            for (TransportLocation location : transportLocationsPerLeg) {
                locationDateFormat = Optional.of(location).map(TransportLocation::getLocationDate).map(LocationDate::getDateFormat).orElse(null);
                locationDateValue = Optional.of(location).map(TransportLocation::getLocationDate).map(LocationDate::getDateValue).orElse(null);

                if (locationDateFormat != null && locationDateValue != null) {
                    if(!isValidDateTimeFormat(location)) {
                        errors.add(ValidationError.builder(messages,locationDateFormat.toString().equals("CCYYMMDD") ? ERROR_215051 : ERROR_215052)
                                .locationDateType(location.getLocationDate().getType() == null ? "" : location.getLocationDate().getType().getDescription())
                                .locationType(location.getLocationType() == null ? "": location.getLocationType().getDescription())
                                .transportsequenceNo(sequenceNumber)
                                .transportstage(stageType == null ? "" : stageType.getDescription())
                                .datevalue(locationDateValue == null ? "" : locationDateValue)
                                .build());
                    }
                }
            }
    }

    private boolean isValidDateTimeFormat(TransportLocation transportLocation) {
        String parsedValue = null;
        String format = transportLocation.getLocationDate().getDateFormat().toString();
        String value =  transportLocation.getLocationDate().getDateValue();
        if (format.equals("CCYYMMDDHHMM")) {
            try {
                parsedValue = LocalDateTime.parse(value, DateTimeFormatter.ofPattern("uuuuMMddHHmm")).toString();
                return true;
            } catch (DateTimeException e) {
                // To do - handle exceptions
            }
        }
        if (format.equals("CCYYMMDDHHMMSS")) {
            try {
                parsedValue = LocalDateTime.parse(value, DateTimeFormatter.ofPattern("uuuuMMddHHmmss")).toString();
                return true;
            } catch (DateTimeException e) {
                // To do - handle exceptions
            }
        }
        if (format.equals("CCYYMMDD")) {
            try {
                parsedValue = LocalDate.parse(value, DateTimeFormatter.ofPattern("uuuuMMdd")).toString();
                return true;
            } catch (DateTimeException e) {
                // To do - handle exceptions
            }
        }
        return parsedValue != null;
    }

    private void checkDateAndPortRules(List<TransportLocation> transportLocationsPerLeg,TransportStageType stageType, List<ValidationError> errors) {

            LocationType locationType = null;
            LocationDateType locationDateType = null;
            String locationIdentifierValue = null;
            String locationDateValue = null;

            for (TransportLocation location : transportLocationsPerLeg) {

                locationType = Optional.of(location).map(TransportLocation::getLocationType).orElse(null);
                locationDateType = Optional.of(location).map(TransportLocation::getLocationDate).map(LocationDate::getType).orElse(null);
                locationDateValue = Optional.of(location).map(TransportLocation::getLocationDate).map(LocationDate::getDateValue).orElse(null);
                locationIdentifierValue = Optional.of(location).map(TransportLocation::getIdentifierValue).orElse(null);


                if (locationType.equals(LocationType.PlaceOfDischarge) && locationDateType.equals(LocationDateType.EstimatedArrivalDate)
                        && locationIdentifierValue == null) {
                    errors.add(ValidationError.builder(messages, ERROR_200117)
                            .datevalue(locationDateValue == null ? "" : locationDateValue)
                            .transportstage(stageType == null ? "" : stageType.getDescription())
                            .build());
                }

                if (locationType.equals(LocationType.PlaceOfLoad) && locationDateType.equals(LocationDateType.EstimatedDepartureDate)
                        && locationIdentifierValue == null) {
                    errors.add(ValidationError.builder(messages, ERROR_200767)
                            .datevalue(locationDateValue)
                            .transportstage(stageType.getDescription())
                            .build());
                }

                if (locationDateValue != null && locationType.equals(LocationDateType.EstimatedArrivalDate)) {
                    LocalDate today = LocalDate.now();
                    String arrivalDateString = locationDateValue;
                    LocalDate arrivalDate = location.getLocationDate().getDateFormat().toLocalDateTime(arrivalDateString).toLocalDate();
                    if ( ChronoUnit.DAYS.between(arrivalDate,today) > 400) {
                        errors.add(ValidationError.builder(messages,ERROR_200116)
                                .datevalue(arrivalDateString)
                                .placeOfDischarge(locationIdentifierValue == null ? "" : locationIdentifierValue)
                                .transportstage(stageType == null ? "" : stageType.getDescription())
                                .systemdate(today.toString())
                                .build());
                    }
                }

                if (locationDateValue != null && locationType.equals(LocationDateType.EstimatedDepartureDate)) {
                    LocalDate today = LocalDate.now();
                    String departureDateString = locationDateValue;
                    LocalDate departureDate = location.getLocationDate().getDateFormat().toLocalDateTime(departureDateString).toLocalDate();
                    if (ChronoUnit.DAYS.between(departureDate, today) > 400) {
                        errors.add(ValidationError.builder(messages, ERROR_200107)
                                .datevalue(departureDateString)
                                .placeOfLoad(locationIdentifierValue == null ? "" : locationIdentifierValue)
                                .transportstage(stageType == null ? "" : stageType.getDescription())
                                .systemdate(today.toString())
                                .build());
                    }
                }
            }
            if (getLocationDateTypeCount(transportLocationsPerLeg,LocationDateType.EstimatedArrivalDate) == 1
                    && getLocationDateTypeCount(transportLocationsPerLeg,LocationDateType.EstimatedDepartureDate) == 1) {
                TransportLocation arrivalLocation = Optional.of(transportLocationsPerLeg.stream()
                        .filter(p -> p.getLocationDate().getType().equals(LocationDateType.EstimatedArrivalDate))
                        .collect(Collectors.toList())
                        .get(0)).orElse(null);
                TransportLocation departureLocation = Optional.of(transportLocationsPerLeg.stream()
                        .filter(p -> p.getLocationDate().getType().equals(LocationDateType.EstimatedDepartureDate))
                        .collect(Collectors.toList())
                        .get(0)).orElse(null);
                String arrivalDateString = arrivalLocation.getLocationDate().getDateValue();
                LocalDate arrivalDate = arrivalLocation.getLocationDate().getDateFormat()
                        .toLocalDateTime(arrivalDateString).toLocalDate();
                String departureDateString = departureLocation.getLocationDate().getDateValue();
                LocalDate departureDate = departureLocation.getLocationDate().getDateFormat()
                        .toLocalDateTime(arrivalDateString).toLocalDate();
                if ( ChronoUnit.DAYS.between(departureDate,arrivalDate) < 0) {
                    errors.add(ValidationError.builder(messages,ERROR_200108)
                            .datevalue1(arrivalDateString)
                            .placeOfDischarge(arrivalLocation.getIdentifierValue())
                            .transportstage(stageType.getDescription())
                            .datevalue2(departureDateString)
                            .build());
                }
            }
    }

    private long getLocationDateTypeCount(List<TransportLocation> transportLocationsPerLeg, LocationDateType locationDateType) {
        return transportLocationsPerLeg.stream()
                .filter(p -> p.getLocationDate().getType().equals(locationDateType)).count();
    }
}