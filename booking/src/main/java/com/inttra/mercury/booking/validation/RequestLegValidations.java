package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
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
                        .locationDateType(LocationDateType.EstimatedArrivalDate.getDescription())
                        .build());
            }

            if (getLocationDateTypeCount(transportLocationsPerLeg, LocationDateType.EstimatedDepartureDate) > 1) {
                errors.add(ValidationError.builder(messages, ERROR_215329)
                        .locationDateType(LocationDateType.EstimatedDepartureDate.getDescription())
                        .build());
            }
        }
    }

    private void checkTimeComponent(Contract contract, List<ValidationError> errors) {
        for (TransportLeg transportLeg : contract.calcTrasnportLegs()) {
            TransportLocation startLocation = null;
            TransportLocation endLocation = null;
            TransportStageType stageType = null;
            LocationType startLocationType = null;
            LocationType endLocationType = null;
            LocationDate startLocationDate = null;
            LocationDate endLocationDate = null;
            LocationDateType startLocationDateType = null;
            LocationDateType endLocationDateType = null;
            DateFormat startLocationDateFormat = null;
            DateFormat endLocationDateFormat = null;
            String startLocationDateValue = null;
            String endLocationDateValue = null;
            if (transportLeg != null) {
                startLocation = Optional.of(transportLeg).map(TransportLeg::getStartLocation).orElse(null);
                endLocation = Optional.of(transportLeg).map(TransportLeg::getEndLocation).orElse(null);
                stageType = Optional.of(transportLeg).map(TransportLeg::getStage).orElse(null);
            }
            if (startLocation != null) {
                startLocationType = Optional.of(startLocation).map(TransportLocation::getLocationType).orElse(null);
                startLocationDate = Optional.of(startLocation).map(TransportLocation::getLocationDate).orElse(null);
            }
            if (endLocation != null) {
                endLocationType = Optional.of(endLocation).map(TransportLocation::getLocationType).orElse(null);
                endLocationDate = Optional.of(endLocation).map(TransportLocation::getLocationDate).orElse(null);
            }
            if (startLocationDate != null) {
                startLocationDateType = Optional.of(startLocationDate).map(LocationDate::getType).orElse(null);
                startLocationDateFormat = Optional.of(startLocationDate).map(LocationDate::getDateFormat).orElse(null);
                startLocationDateValue = Optional.of(startLocationDate).map(LocationDate::getDateValue).orElse(null);
            }

            if (endLocationDate != null) {
                endLocationDateType = Optional.of(endLocationDate).map(LocationDate::getType).orElse(null);
                endLocationDateFormat = Optional.of(endLocationDate).map(LocationDate::getDateFormat).orElse(null);
                endLocationDateValue = Optional.of(endLocationDate).map(LocationDate::getDateValue).orElse(null);
            }

            if (startLocation != null && startLocationDate != null
                    && startLocationDateFormat != null && startLocationDateValue != null) {
                if(!isValidDateTimeFormat(startLocation)) {
                    errors.add(ValidationError.builder(messages,startLocationDateFormat.toString().equals("CCYYMMDD") ? ERROR_215051 : ERROR_215052)
                            .locationDateType(startLocationDateType == null ? "" : startLocationDateType.getDescription())
                            .locationType(startLocationType == null ? "": startLocationType.getDescription())
                            .transportsequenceNo(contract.calcTrasnportLegs().indexOf(transportLeg))
                            .transportstage(stageType == null ? "" : stageType.getDescription())
                            .datevalue(startLocationDateValue == null ? "" : startLocationDateValue)
                            .build());
                }
            }
            if (endLocation != null && endLocationDate != null
                    && endLocationDateFormat != null && endLocationDateValue != null) {
                if(!isValidDateTimeFormat(endLocation)) {
                    errors.add(ValidationError.builder(messages,endLocationDateFormat.toString().equals("CCYYMMDD") ? ERROR_215051 : ERROR_215052)
                            .locationDateType(endLocationDateType == null ? "" : endLocationDateType.getDescription())
                            .locationType(endLocationType == null ? "": endLocationType.getDescription())
                            .transportsequenceNo(contract.calcTrasnportLegs().indexOf(transportLeg))
                            .transportstage(stageType == null ? "" : stageType.getDescription())
                            .datevalue(endLocationDateValue == null ? "" : endLocationDateValue)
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

    private void checkArrivalDatePortOfDischarge(Contract contract, List<ValidationError> errors) {

        for (TransportLeg transportLeg : contract.calcTrasnportLegs()) {
            List<TransportLocation> transportLocationsPerLeg = new ArrayList<>();
            if (transportLeg.getStartLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getStartLocation());
            }
            if (transportLeg.getEndLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getEndLocation());
            }

            for (TransportLocation transportLocation : transportLocationsPerLeg) {
                if (transportLocation.getLocationType() != null
                        && transportLocation.getLocationType().equals(LocationType.PlaceOfDischarge)
                        && transportLocation.getIdentifierValue() == null
                        && transportLocation.getLocationDate().getType().equals(LocationDateType.EstimatedArrivalDate)) {
                    errors.add(ValidationError.builder(messages, ERROR_200117)
                            .datevalue(transportLocation.getLocationDate().getDateValue())
                            .transportstage(transportLeg.getStage().getDescription())
                            .build());
                }

                if (transportLocation.getLocationDate().getDateValue() != null
                        && transportLocation.getLocationDate().getType().equals(LocationDateType.EstimatedArrivalDate)) {
                    LocalDate today = LocalDate.now();
                    String arrivalDateString = transportLocation.getLocationDate().getDateValue();
                    LocalDate arrivalDate = transportLocation.getLocationDate()
                            .getDateFormat().toLocalDateTime(arrivalDateString).toLocalDate();
                    if ( ChronoUnit.DAYS.between(arrivalDate,today) > 400) {
                        errors.add(ValidationError.builder(messages,ERROR_200116)
                                .datevalue(arrivalDateString)
                                .placeOfDischarge(transportLocation.getIdentifierValue())
                                .transportstage(transportLeg.getStage().getDescription())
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
                            .transportstage(transportLeg.getStage().getDescription())
                            .datevalue2(departureDateString)
                            .build());
                }
            }

            for (TransportLocation transportLocation : transportLocationsPerLeg) {
                if (transportLocation.getLocationType() != null
                        && transportLocation.getLocationType().equals(LocationType.PlaceOfLoad)
                        && transportLocation.getIdentifierValue() == null
                        && transportLocation.getLocationDate().getType().equals(LocationDateType.EstimatedDepartureDate)) {
                    errors.add(ValidationError.builder(messages, ERROR_200767)
                            .datevalue(transportLocation.getLocationDate().getDateValue())
                            .transportstage(transportLeg.getStage().getDescription())
                            .build());
                }

                if (transportLocation.getLocationDate().getDateValue() != null
                        && transportLocation.getLocationDate().getType().equals(LocationDateType.EstimatedDepartureDate)) {
                    LocalDate today = LocalDate.now();
                    String departureDateString = transportLocation.getLocationDate().getDateValue();
                    LocalDate departureDate = transportLocation.getLocationDate()
                            .getDateFormat().toLocalDateTime(departureDateString).toLocalDate();
                    if ( ChronoUnit.DAYS.between(departureDate,today) > 400) {
                        errors.add(ValidationError.builder(messages,ERROR_200107)
                                .datevalue(departureDateString)
                                .placeOfDischarge(transportLocation.getIdentifierValue())
                                .transportstage(transportLeg.getStage().getDescription())
                                .systemdate(today.toString())
                                .build());
                    }
                }
            }
        }
    }

    private long getLocationDateTypeCount(List<TransportLocation> transportLocationsPerLeg, LocationDateType locationDateType) {
        return transportLocationsPerLeg.stream()
                .filter(p -> p.getLocationDate().getType().equals(locationDateType)).count();
    }
}