package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.util.MessageSupport;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.NoArgsConstructor;


@NoArgsConstructor
public class HeaderLocationValidations {
    private static final MessageSupport messages = new MessageSupport("LocationValidations");

    public List<ValidationError> executeHeaderLocationRules(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        //To do - Other International languages
        if (contract == null
                || context == null
                || contract.getTransactionLocationIdentifiers() == null
                || contract.getTransactionLocationIdentifiers().isEmpty()
                ) {
            return errors;
        }

        placeOfReceiptIsRequired(contract,errors);
        placeOfDeliveryIsRequired(contract,errors);
        comparePlaceOfReceiptPlaceOfDelivery(context,errors);
        checkLocationTypeCount(contract,errors);
        validateResolvedLocationIdentifiers(contract,errors, context);
        return errors;
    }

    //200031 -- Error Code
    private void comparePlaceOfReceiptPlaceOfDelivery(ValidationContext context, List<ValidationError> errors) {
        Integer placeOfReceipt = null;
        Integer placeOfDelivery = null;

        List<LocationAdditionalInfo> allPlaceOfReceipt = getSpecificLocationInfoList(context,LocationType.PlaceOfReceipt);
        List<LocationAdditionalInfo> allPlaceOfDelivery = getSpecificLocationInfoList(context,LocationType.PlaceOfDelivery);

        if(allPlaceOfReceipt.size() == 1) {
            placeOfReceipt = allPlaceOfReceipt.get(0).getGeography().getLocationId();
        }
        if(allPlaceOfDelivery.size() == 1) {
            placeOfDelivery = allPlaceOfDelivery.get(0).getGeography().getLocationId();
        }
        if (placeOfReceipt != null && placeOfDelivery != null && placeOfReceipt.equals(placeOfDelivery)) {
            errors.add(
                    new ValidationError(
                            "LV-1",
                            messages.resolveMessage(
                                    "LV-1",
                                    MessageSupport.newELContext("PlaceOfReceipt", placeOfReceipt, "PlaceOfDelivery", placeOfDelivery))));
        }
    }
    //221020 -- Error Code
    private void checkLocationTypeCount(Contract contract, List<ValidationError> errors) {

        for (LocationType locationType : LocationType.values()) {

            if(!(LocationType.ProhibitedTransshipmentLocation == locationType)
                    && !(LocationType.RequestedTransshipmentLocation == locationType)) {
                if (getLocationTypeCount( contract.getTransactionLocationIdentifiers(), locationType) > 1) {
                    errors.add(
                            new ValidationError(
                                    "LV-2",
                                    messages.resolveMessage(
                                            "LV-2",
                                            MessageSupport.newELContext("locationType", locationType.getDescription()))));
                }
            }
        }
    }

    private long getLocationTypeCount(List<LocationIdentifier> locationIdentifiers, LocationType locationType) {
        return locationIdentifiers.stream().filter(p -> p.getLocationType().equals(locationType)).count();
    }

    private List<LocationIdentifier> getSpecificLocationType(List<LocationIdentifier> locationIdentifiers, LocationType locationType) {
        return locationIdentifiers.stream()
                .filter(p -> p.getLocationType() != null && p.getLocationType().equals(locationType))
                .collect(Collectors.toList());
    }

    private List<LocationAdditionalInfo> getSpecificLocationInfoList(ValidationContext context, LocationType locationType) {
        return context.getTransactionLocationAddInfoList()
                .stream()
                .filter(locationAdditionalInfo -> locationAdditionalInfo != null
                        && locationAdditionalInfo.getLocationType() != null
                        && locationAdditionalInfo.getGeography() != null)
                .filter(locationAdditionalInfo -> (locationAdditionalInfo.getLocationType() == locationType))
                .filter(locationAdditionalInfo -> (locationAdditionalInfo.getGeography().getLocationId() != null))
                .collect(Collectors.toList());
    }

    //200030 -- Error Code
    private void placeOfReceiptIsRequired(Contract contract, List<ValidationError> errors) {
        if (getSpecificLocationType(contract.getTransactionLocationIdentifiers(),LocationType.PlaceOfReceipt).isEmpty()) {

            errors.add(
                    new ValidationError(
                            "LV-3",
                            messages.resolveMessage(
                                    "LV-3",
                                    MessageSupport.newELContext("PlaceOfReceipt", ""))));
        }
    }

    //200042 -- Error Code
    private void placeOfDeliveryIsRequired(Contract contract, List<ValidationError> errors) {
        if (getSpecificLocationType(contract.getTransactionLocationIdentifiers(),LocationType.PlaceOfDelivery).isEmpty()) {
            errors.add(
                    new ValidationError(
                            "LV-4",
                            messages.resolveMessage(
                                    "LV-4",
                                    MessageSupport.newELContext("PlaceOfDelivery", ""))));
        }
    }


    // This method will check if the provided locationType is resolved.
    private boolean locationIsResolved(LocationType locationType, ValidationContext context){

        List<LocationAdditionalInfo> locationAdditionalInfos = context.getTransactionLocationAddInfoList()
            .stream()
            .filter(locationAdditionalInfo -> locationAdditionalInfo != null
                    && locationAdditionalInfo.getLocationType() != null
                    && locationAdditionalInfo.getGeography() != null)
            .filter(locationAdditionalInfo -> (locationAdditionalInfo.getLocationType() == locationType))
            .filter(locationAdditionalInfo -> (locationAdditionalInfo.getGeography().getLocationId() != null))
            .collect(Collectors.toList());

        return  (locationType == LocationType.ProhibitedTransshipmentLocation ||
            locationType == LocationType.RequestedTransshipmentLocation) ?
            locationAdditionalInfos.size() > 0 :
            locationAdditionalInfos.size() == 1;

    }

    //215020 -- Error Code for invalid UNLOC Code
    //221023 -- Error Code for invalid Alias
    private void validateResolvedLocationIdentifiers(Contract contract, List<ValidationError> errors, ValidationContext context) {
        Set<LocationType> validSet
                = new HashSet<LocationType>
                (Arrays.asList(
                    LocationType.BLReleaseOffice,
                    LocationType.GoodsOrigin,
                    LocationType.PlaceOfReceipt,
                    LocationType.PlaceOfDelivery,
                    LocationType.ProhibitedTransshipmentLocation,
                    LocationType.RequestedTransshipmentLocation,
                    LocationType.BookingOffice));

        for (LocationIdentifier locationIdentifier : contract.getTransactionLocationIdentifiers() ) {
            if( validSet.contains(locationIdentifier.getLocationType()) && !Strings.isNullOrEmpty(locationIdentifier.getIdentifierValue()) ){
                if(!locationIsResolved(locationIdentifier.getLocationType(),context)){
                    String errorKey = locationIdentifier.getIdentifierType() == LocationIdentifierType.UNLOC ? "LV-5" : "LV-6";

                    errors.add(
                        new ValidationError(
                            errorKey,
                            messages.resolveMessage(
                                errorKey,
                                MessageSupport.newELContext("locationType", locationIdentifier.getLocationType().getDescription(), "identifierValue",locationIdentifier.getIdentifierValue() ))));
                }
            }
        }
    }
}
