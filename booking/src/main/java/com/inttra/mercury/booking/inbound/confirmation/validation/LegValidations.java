package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.google.inject.Singleton;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Common.Artifacts.TransportLeg;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.TransportStageType;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.NoArgsConstructor;

@Singleton
@NoArgsConstructor
public class LegValidations {
    static final String ERROR_215047 = "215047";
    static final String ERROR_224091 = "224091";
    static final String ERROR_215050 = "215050";

    private static final MessageSupport messages = new MessageSupport("LegValidations");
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
            });
        return errorList;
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
                            .transportstage(transportLeg.getStage().toString())
                            .build());
                  } else if (LocationIdentifierType.PartnerAlias.equals(
                      location.getIdentifierType())) {
                    validationErrorList.add(ValidationError.builder(messages, ERROR_224091)
                            .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                            .identifierValue(location.getIdentifierValue())
                            .transportsequenceNo(transportLeg.getSequenceNumber())
                            .transportstage(transportLeg.getStage().toString())
                            .build());
                  }
                }
                if (!isCountryValid(locationAdditionalInfo)) {
                  validationErrorList.add(ValidationError.builder(messages, ERROR_215050)
                          .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                          .identifierValue((location.getCountry() == null || location.getCountry().getCountryCodeValue() == null) ? "" : location.getCountry().getCountryCodeValue())
                          .transportsequenceNo(transportLeg.getSequenceNumber())
                          .transportstage(transportLeg.getStage().toString())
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
                locationAdditionalInfo.getIdentifierValue().equals(location.getIdentifierValue()) &&
                    locationAdditionalInfo.getLocationType().equals(location.getLocationType()))
            .findFirst();
    }
}
