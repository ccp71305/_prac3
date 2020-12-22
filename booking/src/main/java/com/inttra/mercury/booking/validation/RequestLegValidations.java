package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.TransportLocation;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.util.MessageSupport;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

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
    static final String ERROR_200097 = "200097";
    static final String ERROR_221028 = "221028";
    static final String ERROR_215043 = "215043";
    static final String ERROR_215047 = "215047";
    static final String ERROR_215050 = "215050";

    private static final MessageSupport messages = new MessageSupport("LegValidations");

    public List<ValidationError> executeRequestLegRules(BookingRequestContract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        if (contract == null || contract.calcTrasnportLegs() == null || contract.calcTrasnportLegs().isEmpty()) {
            return errors;
        }
        executeAllRulesPerLeg(contract,context,errors);
        return errors;
    }

    private void executeAllRulesPerLeg(Contract contract, ValidationContext context,List<ValidationError> errors) {

        List<Location> transportLocationsPerLeg;
        for (TransportLeg transportLeg : contract.calcTrasnportLegs()) {
            transportLocationsPerLeg = new ArrayList<>();
            if (transportLeg.getStartLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getStartLocation());
            }
            if (transportLeg.getEndLocation() != null) {
                transportLocationsPerLeg.add(transportLeg.getEndLocation());
            }

            checkDateTypeCountPerLeg(transportLocationsPerLeg,errors);
            checkTimeComponent(transportLocationsPerLeg,transportLeg.getStage(),transportLeg.getSequenceNumber(),errors);
            executeLocationRules(context,transportLocationsPerLeg,transportLeg.getStage(),transportLeg.getSequenceNumber(),errors);
        }
    }

    private void checkDateTypeCountPerLeg(List<Location> transportLocationsPerLeg, List<ValidationError> errors) {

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

    private void checkTimeComponent(List<Location> transportLocationsPerLeg,TransportStageType stageType, String sequenceNumber, List<ValidationError> errors) {
            DateFormat locationDateFormat;
            String locationDateValue;

            for (Location location : transportLocationsPerLeg) {
                if (location.getLocationDate() != null) {
                    locationDateFormat = location.getLocationDate().getDateFormat();
                    locationDateValue = location.getLocationDate().getDateValue();

                    if (locationDateFormat != null && locationDateValue != null && !isValidDateTimeFormat(locationDateFormat.toString(), locationDateValue)) {
                        errors.add(ValidationError.builder(messages, locationDateFormat.toString().equals("CCYYMMDD") ? ERROR_215051 : ERROR_215052)
                                .locationDateType(location.getLocationDate().getType() == null ? "" : location.getLocationDate().getType().getDescription())
                                .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                                .transportsequenceNo(sequenceNumber == null ? "" : sequenceNumber)
                                .transportstage(stageType == null ? "" : stageType.getDescription())
                                .datevalue(locationDateValue)
                                .build());
                    }
                }
            }
    }

    private boolean isValidDateTimeFormat(String format, String value) {
        String parsedValue = null;
        if (format.equals("CCYYMMDDHHMM")) {
            try {
                parsedValue = LocalDateTime.parse(value, DateTimeFormatter.ofPattern("uuuuMMddHHmm")).toString();
            } catch (DateTimeException e) {
                parsedValue = null;
            }
        }
        if (format.equals("CCYYMMDDHHMMSS")) {
            try {
                parsedValue = LocalDateTime.parse(value, DateTimeFormatter.ofPattern("uuuuMMddHHmmss")).toString();
            } catch (DateTimeException e) {
                parsedValue = null;
            }
        }
        if (format.equals("CCYYMMDD")) {
            try {
                parsedValue = LocalDate.parse(value, DateTimeFormatter.ofPattern("uuuuMMdd")).toString();
            } catch (DateTimeException e) {
                parsedValue = null;
            }
        }
        return parsedValue != null;
    }

    private void executeLocationRules(ValidationContext context,List<Location> transportLocationsPerLeg,
                                      TransportStageType stageType, String sequenceNumber,List<ValidationError> errors) {

            LocationType locationType;
            LocationDateType locationDateType;
            String locationIdentifierValue;
            String locationDateValue;

            for (Location location : transportLocationsPerLeg) {

                locationType = location.getLocationType();
                if (location.getLocationDate() != null) {
                    locationDateType = location.getLocationDate().getType();
                    locationDateValue = location.getLocationDate().getDateValue();
                    locationIdentifierValue = location.getIdentifierValue();

                    // Date and Port Rules
                    if (locationDateType != null) {
                        if (locationDateType.equals(LocationDateType.EstimatedArrivalDate)) {
                            Boolean isError = false;
                                if (locationType == null) {
                                    isError = true;
                                }
                                if (!isError && !locationType.equals(LocationType.PlaceOfDischarge)) {
                                    isError = true;
                                }
                                if (!isError && locationType.equals(LocationType.PlaceOfDischarge)) {
                                    if (location.getIdentifierType() != null && locationIdentifierValue == null) {
                                        isError = true;
                                    }
                                    // if non of unloc code and city is provided
                                    if (location.getIdentifierType() == null && locationIdentifierValue == null) {
                                        if (location.getCity() == null) {
                                            isError = true;
                                        }
                                    }
                                }
                                if (isError) {
                                    errors.add(ValidationError.builder(messages, ERROR_200117)
                                            .datevalue(locationDateValue == null ? "" : locationDateValue)
                                            .transportstage(stageType == null ? "" : stageType.getDescription())
                                            .build());
                                }
                        }

                        if (locationDateType.equals(LocationDateType.EstimatedDepartureDate)) {
                            Boolean isError = false;
                            if (locationType == null) {
                                isError = true;
                            }
                            if (!isError && !locationType.equals(LocationType.PlaceOfLoad)) {
                                isError = true;
                            }
                            if (!isError && locationType.equals(LocationType.PlaceOfLoad)) {
                                if (location.getIdentifierType() != null && locationIdentifierValue == null) {
                                    isError = true;
                                }
                                // if non of unloc code and city is provided
                                if (location.getIdentifierType() == null && locationIdentifierValue == null) {
                                    if (location.getCity() == null) {
                                        isError = true;
                                    }
                                }
                            }
                            if (isError) {
                                errors.add(ValidationError.builder(messages, ERROR_200767)
                                        .datevalue(locationDateValue == null ? "" : locationDateValue)
                                        .transportstage(stageType == null ? "" : stageType.getDescription())
                                        .build());
                            }
                        }

                        if (locationDateValue != null) {
                            LocalDate today = LocalDate.now();
                            DateFormat dateFormat = DateFormat.CCYYMMDD;
                            locationDateValue = locationDateValue.length() > 8 ? locationDateValue.substring(0, 8) : locationDateValue;
                            LocalDate localDate = isValidDateTimeFormat(dateFormat.toString(), locationDateValue) ? dateFormat.toLocalDateTime(locationDateValue).toLocalDate() : null;

                            if (localDate != null && Math.abs(ChronoUnit.DAYS.between(localDate, today)) > 400) {
                                if (locationDateType.equals(LocationDateType.EstimatedArrivalDate)) {
                                    errors.add(ValidationError.builder(messages, ERROR_200116)
                                            .datevalue(locationDateValue)
                                            .placeOfDischarge(locationIdentifierValue == null ? "" : locationIdentifierValue)
                                            .transportstage(stageType == null ? "" : stageType.getDescription())
                                            .systemdate(today.toString())
                                            .build());
                                }
                                if (locationDateType.equals(LocationDateType.EstimatedDepartureDate)) {
                                    errors.add(ValidationError.builder(messages, ERROR_200107)
                                            .datevalue(locationDateValue)
                                            .placeOfLoad(locationIdentifierValue == null ? "" : locationIdentifierValue)
                                            .transportstage(stageType == null ? "" : stageType.getDescription())
                                            .systemdate(today.toString())
                                            .build());
                                }
                            }
                        }
                    }
                }

                // Location specific rules
                Optional<LocationAdditionalInfo> locationAdditionalInfo = context.getTransactionLocationAddInfoList().stream()
                        .filter(locaAddInfo -> locaAddInfo.getIdentifierValue() != null && locaAddInfo.getIdentifierValue().equalsIgnoreCase(location.getIdentifierValue()))
                        .findFirst();
                // If LocationAdditionalInfo is not found Or not resolved.
                if (location.getIdentifierValue() != null) {
                    Boolean isError = false;
                    if (!locationAdditionalInfo.isPresent()) {
                        isError = true;
                    }
                    if (locationAdditionalInfo.isPresent() && !locationAdditionalInfo.get().isResolved()) {
                        isError = true;
                    }
                    if (isError) {
                        String errorKey = location.getIdentifierType() == LocationIdentifierType.UNLOC ? ERROR_215047 : ERROR_221028;
                        errors.add(ValidationError.builder(messages, errorKey)
                                .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                                .identifierValue(location.getIdentifierValue())
                                .transportstage(stageType == null ? "" : stageType.getDescription())
                                .transportsequenceNo(sequenceNumber == null ? "" : sequenceNumber)
                                .build());
                    }
                }

                // Location code or Name must be provided
                if (StringUtils.isEmpty(location.getIdentifierValue()) && StringUtils.isEmpty(location.getCity())) {
                    errors.add(ValidationError.builder(messages, ERROR_200097)
                            .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                            .transportstage(stageType == null ? "" : stageType.getDescription())
                            .transportsequenceNo(sequenceNumber == null ? "" : sequenceNumber)
                            .build());
                }

                if (location.getCountry() != null && StringUtils.isNotBlank(location.getCountry().getCountryCodeValue()) && !location.isResolvedCountry(location,context)) {
                    errors.add(ValidationError.builder(messages,ERROR_215050)
                            .locationType(location.getLocationType() == null ? "" :location.getLocationType().getDescription())
                            .identifierValue((location.getCountry() == null || location.getCountry().getCountryCodeValue() == null) ? "" : location.getCountry().getCountryCodeValue())
                            .transportstage(stageType == null ? "" : stageType.getDescription())
                            .transportsequenceNo(sequenceNumber == null ? "" : sequenceNumber)
                            .build());
                }
            }
            // if departure date is after arrival date throw error
            if (getLocationDateTypeCount(transportLocationsPerLeg,LocationDateType.EstimatedArrivalDate) == 1
                    && getLocationDateTypeCount(transportLocationsPerLeg,LocationDateType.EstimatedDepartureDate) == 1) {
                LocalDate arrivalDate;
                LocalDate departureDate;
                String arrivalDateString;
                String departureDateString;
                Location arrivalLocation;
                Location departureLocation;
                arrivalLocation = getSpecificLocationByDateType(transportLocationsPerLeg,LocationDateType.EstimatedArrivalDate).get(0);
                departureLocation = getSpecificLocationByDateType(transportLocationsPerLeg,LocationDateType.EstimatedDepartureDate).get(0);

                if (arrivalLocation != null && departureLocation != null) {
                    if (arrivalLocation.getLocationDate() != null && departureLocation.getLocationDate() != null) {
                        arrivalDateString = arrivalLocation.getLocationDate().getDateValue();
                        departureDateString = departureLocation.getLocationDate().getDateValue();
                        if (arrivalDateString != null && departureDateString != null) {
                            arrivalDateString = arrivalDateString.length() > 8 ? arrivalDateString.substring(0, 8) : arrivalDateString;
                            arrivalDate = isValidDateTimeFormat(DateFormat.CCYYMMDD.toString(), arrivalDateString) ? DateFormat.CCYYMMDD.toLocalDateTime(arrivalDateString).toLocalDate() : null;
                            departureDateString = departureDateString.length() > 8 ? departureDateString.substring(0, 8) : departureDateString;
                            departureDate = isValidDateTimeFormat(DateFormat.CCYYMMDD.toString(), departureDateString) ? DateFormat.CCYYMMDD.toLocalDateTime(departureDateString).toLocalDate() : null;
                            if ( arrivalDate != null && departureDate != null && ChronoUnit.DAYS.between(departureDate,arrivalDate) < 0) {
                                errors.add(ValidationError.builder(messages,ERROR_200108)
                                        .datevalue1(arrivalDateString)
                                        .placeOfDischarge(Strings.nullToEmpty(arrivalLocation.getCity()))
                                        .placeOfLoad(Strings.nullToEmpty(departureLocation.getCity()))
                                        .transportstage(stageType == null ? "" : stageType.getDescription())
                                        .datevalue2(departureDateString)
                                        .build());
                            }
                        }
                    }
                }
            }

        // max occurrence count for each Location Type
        if (getLocationTypeCount(transportLocationsPerLeg, LocationType.PlaceOfLoad) > 1) {
            errors.add(ValidationError.builder(messages, ERROR_215043)
                    .locationType(LocationType.PlaceOfLoad.getDescription())
                    .transportstage(stageType == null ? "" : stageType.getDescription())
                    .transportsequenceNo(sequenceNumber == null ? "" : sequenceNumber)
                    .build());
        }
        if (getLocationTypeCount(transportLocationsPerLeg, LocationType.PlaceOfDischarge) > 1) {
            errors.add(ValidationError.builder(messages, ERROR_215043)
                    .locationType(LocationType.PlaceOfDischarge.getDescription())
                    .transportstage(stageType == null ? "" : stageType.getDescription())
                    .transportsequenceNo(sequenceNumber == null ? "" : sequenceNumber)
                    .build());
        }
    }

    private long getLocationDateTypeCount(List<Location> transportLocationsPerLeg, LocationDateType locationDateType) {
        return transportLocationsPerLeg.stream()
                .filter(p -> p.getLocationDate() != null && p.getLocationDate().getType() != null
                        && p.getLocationDate().getType().equals(locationDateType)).count();
    }

    private List<Location> getSpecificLocationByDateType(List<Location> transportLocationsPerLeg, LocationDateType locationDateType) {
        return transportLocationsPerLeg.stream()
                .filter(p ->
                        p.getLocationDate() != null
                                && p.getLocationDate().getType() != null
                                && p.getLocationDate().getType().equals(locationDateType))
                .collect(Collectors.toList());
    }

    private long getLocationTypeCount(List<Location> locationList, LocationType locationType) {
        return locationList.stream().filter(p -> locationType.equals(p.getLocationType())).count();
    }
}