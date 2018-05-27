package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.common.base.Strings;
import com.google.inject.Singleton;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.LocationNetworkInfo;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.Common.Types.DateFormat;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationDate;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationDateType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.DateValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.NoArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
@NoArgsConstructor
public class LegValidations extends DateValidations {
    static final String ERROR_215047 = "215047";
    static final String ERROR_224091 = "224091";
    static final String ERROR_215050 = "215050";
    static final String ERROR_215327 = "215327";
    static final String ERROR_215328 = "215328";
    static final String ERROR_224092 = "224092";
    static final String ERROR_215051 = "215051";
    static final String ERROR_215052 = "215052";
    static final String ERROR_206106 = "206106";
    static final String ERROR_206108 = "206108";
    static final String ERROR_206117 = "206117";
    static final String ERROR_215042 = "215042";
    static final String ERROR_DATE_FORMAT = "dd-MMM-yyyy";

    private static final MessageSupport messages = new MessageSupport("LegValidations");
    private static final Logger logger = LoggerFactory.getLogger(LegValidations.class);

    private static final List<TransportStageType> acceptedTransportTypeList =
        Arrays.asList(TransportStageType.MainCarriage, TransportStageType.OnCarriage, TransportStageType.PreCarriage);
    private static final List<LocationType> acceptedLocationTypeList =
        Arrays.asList(LocationType.PlaceOfLoad, LocationType.PlaceOfDischarge);


    public List<ValidationError> checkTransportLeg(ConfirmPendingMessage confirmPendingMessage, ValidationContext context) {
        List<ValidationError> errorList = new ArrayList<ValidationError>();
        confirmPendingMessage.calcTrasnportLegs().stream()
            .filter(transportLeg -> acceptedTransportTypeList.contains(transportLeg.getStage()))
            .collect(Collectors.toList())
            .forEach(transportLeg -> {
                errorList.addAll(checkTransportLeg(transportLeg, context.getTransactionLocationAddInfoList()));
                errorList.addAll(checkTransportLegDates(transportLeg));
                errorList.addAll(checkTransportVesselFlagCountry(transportLeg, context.getLocationNetworkInfo()));
            });
        return errorList;
    }

    private List<ValidationError> checkTransportVesselFlagCountry(TransportLeg transportLeg, LocationNetworkInfo locationNetworkInfo) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        if(transportLeg.getVesselFlagCountry() != null &&
            !Strings.isNullOrEmpty(transportLeg.getVesselFlagCountry().getCountryCodeType()) &&
            !Strings.isNullOrEmpty(transportLeg.getVesselFlagCountry().getCountryCodeValue())) {
            if(!locationNetworkInfo.getResolvedCountry(transportLeg.getVesselFlagCountry().getCountryCodeType()
                ,transportLeg.getVesselFlagCountry().getCountryCodeValue()).isPresent()) {
                validationErrorList.add(ValidationError.builder(messages, ERROR_215042)
                    .identifierValue(transportLeg.getVesselFlagCountry().getCountryCodeValue())
                    .transportsequenceNo(transportLeg.getSequenceNumber())
                    .transportstage(transportLeg.getStage().getDescription()).build());
            }
        }
        return validationErrorList;
    }



    private List<ValidationError> checkTransportLegDates(TransportLeg transportLeg) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        Arrays.asList(transportLeg.getStartLocation(), transportLeg.getEndLocation()).stream()
            .filter(Objects::nonNull).collect(Collectors.toList())
            .forEach(location -> {
                validationErrorList.addAll(checkForEstimatedArrivalDate(location, transportLeg.getSequenceNumber(), transportLeg.getStage()));
                validationErrorList.addAll(checkForEstimatedDepartureDate(location, transportLeg.getSequenceNumber(), transportLeg.getStage()));
                validationErrorList.addAll(checkForClosingDate(location, transportLeg.getSequenceNumber(), transportLeg.getStage()));
            });

        if(transportLeg.getStartLocation() != null) {
            validationErrorList.addAll(checkIfEstimatedDepatureDateIsInRange(transportLeg.getStartLocation(), transportLeg.getStage()));
            validationErrorList.addAll(checkIfClosingDateIsInRange(transportLeg.getStartLocation(), transportLeg.getStage()));
        }

        if(transportLeg.getEndLocation() != null) {
            validationErrorList.addAll(checkIfEstimatedArrivalDateIsInRange(transportLeg.getEndLocation(), transportLeg.getStage()));
        }
        return validationErrorList;
    }

    private  List<ValidationError> checkIfEstimatedDepatureDateIsInRange(Location location, TransportStageType transportStageType) {
        return checkIfLocationDateIsInRange(location, LocationDateType.EstimatedDepartureDate, ERROR_206106,transportStageType);
    }

    private  List<ValidationError> checkIfClosingDateIsInRange(Location location, TransportStageType transportStageType) {
        return checkIfLocationDateIsInRange(location, LocationDateType.ClosingDate, ERROR_206108,transportStageType);
    }

    private  List<ValidationError> checkIfEstimatedArrivalDateIsInRange(Location location, TransportStageType transportStageType) {
        return checkIfLocationDateIsInRange(location, LocationDateType.EstimatedArrivalDate, ERROR_206117,transportStageType);
    }

    private List<ValidationError> checkIfLocationDateIsInRange(Location location ,LocationDateType locationDateType,
                                                               String errorKey, TransportStageType transportStageType) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        Optional<LocationDate> locationDate = getLocationDateForType(location, locationDateType);
        if(locationDate.isPresent() && isValidDateValue(locationDate.get()) && !isDateWithinRange(locationDate.get())) {
            validationErrorList.add(ValidationError.builder(messages, errorKey)
                .datevalue(locationDate.get().getDateValue()).systemdate(getSystemDate())
                .transportstage(transportStageType.getDescription()).identifierValue(location.getIdentifierValue())
                .locationname(location.getCity()).build());
        }
        return validationErrorList;
    }

    private List<ValidationError> checkForEstimatedArrivalDate(Location location, String transportSequenceNumber,
                                                               TransportStageType transportStageType) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        Optional<LocationDate> locationDate = getLocationDateForType(location, LocationDateType.EstimatedArrivalDate);
        if(locationDate.isPresent()){
            if (!LocationType.PlaceOfDischarge.equals(location.getLocationType())) {
                validationErrorList.add(ValidationError.builder(messages, ERROR_215327)
                        .datevalue(locationDate.get().formatDate(ERROR_DATE_FORMAT))
                        .transportstage(transportStageType.getDescription()).build());
            }
            validationErrorList.addAll(checkForDateFormat(locationDate.get(),
                location.getLocationType(), transportSequenceNumber,transportStageType));
        }
        return validationErrorList;
    }

    private List<ValidationError> checkForEstimatedDepartureDate(Location location, String transportSequenceNumber,
                                                                 TransportStageType transportStageType) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        Optional<LocationDate> locationDate = getLocationDateForType(location, LocationDateType.EstimatedDepartureDate);
        if(locationDate.isPresent()){
            if(!LocationType.PlaceOfLoad.equals(location.getLocationType())) {
                validationErrorList.add(ValidationError.builder(messages,ERROR_215328)
                    .datevalue(locationDate.get().formatDate(ERROR_DATE_FORMAT))
                    .transportstage(transportStageType.getDescription()).build());
            }
            validationErrorList.addAll(checkForDateFormat(locationDate.get(), location.getLocationType(),
                transportSequenceNumber,transportStageType));
        }
        return validationErrorList;
    }

    private List<ValidationError> checkForClosingDate(Location location, String transportSequenceNumber,
                                                      TransportStageType transportStageType) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        Optional<LocationDate> locationDate = getLocationDateForType(location, LocationDateType.ClosingDate);
        if(locationDate.isPresent()){
            if(!LocationType.PlaceOfLoad.equals(location.getLocationType())) {
                validationErrorList.add(ValidationError.builder(messages,ERROR_224092)
                    .datevalue(locationDate.get().formatDate(ERROR_DATE_FORMAT))
                    .transportstage(transportStageType.getDescription()).build());
            }
            validationErrorList.addAll(checkForDateFormat(locationDate.get(), location.getLocationType(),
                transportSequenceNumber,transportStageType));
        }
        return validationErrorList;
    }

    private List<ValidationError> checkForDateFormat(LocationDate locationDate, LocationType locationType,
                                                     String transportSequenceNumber, TransportStageType transportStage) {
        if(locationDate != null && locationDate.getDateFormat() != null) {
            if(!isValidDateValue(locationDate)) {
                if(DateFormat.CCYYMMDD.equals(locationDate.getDateFormat())){
                    return Arrays.asList(ValidationError.builder(messages,ERROR_215051)
                        .locationDateType(locationDate.getType().getDescription()).datevalue(locationDate.getDateValue())
                        .locationType(locationType.getDescription()).transportsequenceNo(transportSequenceNumber)
                        .transportstage(transportStage.getDescription()).build());
                }
                else if(DateFormat.CCYYMMDDHHMM.equals(locationDate.getDateFormat())) {
                    return Arrays.asList(ValidationError.builder(messages,ERROR_215052)
                        .locationDateType(locationDate.getType().getDescription()).datevalue(locationDate.getDateValue())
                        .locationType(locationType.getDescription()).transportsequenceNo(transportSequenceNumber)
                        .transportstage(transportStage.getDescription()).build());
                }
            }
        }
        return Collections.emptyList();
    }

    private Optional<LocationDate> getLocationDateForType(Location location, LocationDateType locationDateType) {
        if(location != null && location.getLocationDates() != null){
            return  location.getLocationDates().stream().filter(Objects::nonNull)
                .filter(locationDate -> locationDateType.equals(locationDate.getType()))
                .findFirst();
        }
        return Optional.empty();
    }

    private List<ValidationError> checkTransportLeg(TransportLeg transportLeg, Set<LocationAdditionalInfo> locationAdditionalInfoList) {
        List<ValidationError> validationErrorList = new ArrayList<>();
        Arrays.asList(transportLeg.getStartLocation(), transportLeg.getEndLocation()).stream()
            .filter(Objects::nonNull).collect(Collectors.toList())
        .forEach(location -> {
            Optional<LocationAdditionalInfo> locationAdditionalInfo = getSpecificLocationAdditionalInfo(location, locationAdditionalInfoList);
              if (acceptedLocationTypeList.contains(location.getLocationType())) {
                if (!isLocationValid(locationAdditionalInfo)) {
                  if (LocationIdentifierType.UNLOC.equals(location.getIdentifierType())) {
                    validationErrorList.add(ValidationError.builder(messages, ERROR_215047)
                            .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                            .identifierValue(location.getIdentifierValue())
                            .transportsequenceNo(transportLeg.getSequenceNumber())
                            .transportstage(transportLeg.getStage().getDescription())
                            .build());
                  } else if (LocationIdentifierType.PartnerAlias.equals(
                      location.getIdentifierType())) {
                    validationErrorList.add(ValidationError.builder(messages, ERROR_224091)
                            .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                            .identifierValue(location.getIdentifierValue())
                            .transportsequenceNo(transportLeg.getSequenceNumber())
                            .transportstage(transportLeg.getStage().getDescription())
                            .build());
                  }
                }
                if (!isCountryValid(locationAdditionalInfo)) {
                  validationErrorList.add(ValidationError.builder(messages, ERROR_215050)
                          .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                          .identifierValue((location.getCountry() == null || location.getCountry().getCountryCodeValue() == null) ? "" : location.getCountry().getCountryCodeValue())
                          .transportsequenceNo(transportLeg.getSequenceNumber())
                          .transportstage(transportLeg.getStage().getDescription())
                          .build());
                }
              }
            });
    return validationErrorList;
  }

    private boolean isLocationValid(Optional<LocationAdditionalInfo> locationAdditionalInfo) {
        return (locationAdditionalInfo.isPresent() && locationAdditionalInfo.get().isResolved());
    }

    private boolean isCountryValid(Optional<LocationAdditionalInfo> locationAdditionalInfo) {
        return (locationAdditionalInfo.isPresent() && locationAdditionalInfo.get().isResolvedCountry());
    }


    private Optional<LocationAdditionalInfo> getSpecificLocationAdditionalInfo(Location location, Set<LocationAdditionalInfo> locationAdditionalInfoList) {
        return locationAdditionalInfoList.stream()
                .filter(locationAdditionalInfo ->
                        locationAdditionalInfo.getIdentifierValue() != null && locationAdditionalInfo.getLocationType() != null &&
                        locationAdditionalInfo.getIdentifierValue().equals(location.getIdentifierValue()) &&
                        locationAdditionalInfo.getLocationType().equals(location.getLocationType()))
                .findFirst();
    }
}
