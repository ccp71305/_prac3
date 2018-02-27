package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.util.MessageSupport;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.NoArgsConstructor;


@NoArgsConstructor
public class HeaderLocationValidations {
    static final String ERROR_200030 = "200030";
	static final String ERROR_221020 = "221020";
	static final String ERROR_200031 = "200031";
	static final String ERROR_200042 = "200042";
	static final String ERROR_215020 = "215020";
	static final String ERROR_221023 = "221023";
	static final String ERROR_215023 = "215023";
	private static final MessageSupport messages = new MessageSupport("LocationValidations");

    public List<ValidationError> executeHeaderLocationRules(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        //To do - Other International languages
        if (contract == null
                || context == null
                || contract.getTransactionLocations() == null
                || contract.getTransactionLocations().isEmpty()
                ) {
            return errors;
        }

        placeOfReceiptIsRequired(contract, errors);
        placeOfDeliveryIsRequired(contract, errors);
        comparePlaceOfReceiptPlaceOfDelivery(context, errors);
        checkLocationTypeCount(contract, errors);
        validateResolvedLocationIdentifiers(contract, errors, context);
        return errors;
    }

    //200031 -- Error Code
    private void comparePlaceOfReceiptPlaceOfDelivery(ValidationContext context, List<ValidationError> errors) {
        Integer placeOfReceipt = null;
        Integer placeOfDelivery = null;

        List<LocationAdditionalInfo> allPlaceOfReceipt = getSpecificLocationInfoList(context, LocationType.PlaceOfReceipt);
        List<LocationAdditionalInfo> allPlaceOfDelivery = getSpecificLocationInfoList(context, LocationType.PlaceOfDelivery);

        if (allPlaceOfReceipt.size() == 1) {
            placeOfReceipt = allPlaceOfReceipt.get(0).getGeography().getLocationId();
        }
        if (allPlaceOfDelivery.size() == 1) {
            placeOfDelivery = allPlaceOfDelivery.get(0).getGeography().getLocationId();
        }
        if (placeOfReceipt != null && placeOfDelivery != null && placeOfReceipt.equals(placeOfDelivery)) {
            errors.add(ValidationError.builder(messages, ERROR_200031)
            		.placeOfReceipt(placeOfReceipt)
            		.placeOfDelivery(placeOfDelivery)
            		.build()); // XXX capitalization
        }
    }

    //221020 -- Error Code
    private void checkLocationTypeCount(Contract contract, List<ValidationError> errors) {

        for (LocationType locationType : LocationType.values()) {

            if (!(LocationType.ProhibitedTransshipmentLocation == locationType)
                    && !(LocationType.RequestedTransshipmentLocation == locationType)) {
                if (getLocationTypeCount( contract.getTransactionLocations(), locationType) > 1) {
                    errors.add(ValidationError.builder(messages, ERROR_221020)
                    		.locationType(locationType.getDescription())
                    		.build());
                }
            }
        }
    }

    private long getLocationTypeCount(List<Location> locationList, LocationType locationType) {
        return locationList.stream().filter(p -> locationType.equals(p.getLocationType())).count();
    }

    private List<Location> getSpecificLocationType(List<Location> locationList, LocationType locationType) {
        return locationList.stream()
                .filter(p -> locationType.equals(p.getLocationType()))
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
        if (getSpecificLocationType(contract.getTransactionLocations(),LocationType.PlaceOfReceipt).isEmpty()) {
            errors.add(ValidationError.builder(messages, ERROR_200030).build());
        }
    }

    //200042 -- Error Code
    private void placeOfDeliveryIsRequired(Contract contract, List<ValidationError> errors) {
        if (getSpecificLocationType(contract.getTransactionLocations(),LocationType.PlaceOfDelivery).isEmpty()) {
            errors.add(ValidationError.builder(messages, ERROR_200042).build());
        }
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

        for (Location location : contract.getTransactionLocations()) {
            if (validSet.contains(location.getLocationType()) && !Strings.isNullOrEmpty(location.getIdentifierValue())) {

                Optional<LocationAdditionalInfo> locationAdditionalInfo = context.getTransactionLocationAddInfoList().stream()
                    .filter(locaAddInfo -> locaAddInfo.getIdentifierValue().equalsIgnoreCase(location.getIdentifierValue()))
                    .findFirst();
                // If LocationAdditionalInfo is not found Or not resolved.
                if ((!locationAdditionalInfo.isPresent()) ||
                        (locationAdditionalInfo.isPresent() && !locationAdditionalInfo.get().isResolved())) {

                    String errorKey = location.getIdentifierType() == LocationIdentifierType.UNLOC ? ERROR_215020 : ERROR_221023;

                    errors.add(ValidationError.builder(messages, errorKey)
                            .locationType(location.getLocationType().getDescription())
                            .identifierValue(location.getIdentifierValue())
                            .build());
                }
            }
        }
        for (Location location : contract.getTransactionLocations()) {
            // If LocationAdditionalInfo is not found Or not resolved.
            if (raiseErrorForCountry(location,context)) {
                String errorKey = ERROR_215023;
                errors.add(ValidationError.builder(messages,errorKey)
                        .locationType(location.getLocationType().getDescription())
                        .identifierValue(location.getCountry().getCountryCodeValue())
                        .build());
            }
        }
    }

    private boolean raiseErrorForCountry(Location location, ValidationContext context) {
        return ((Optional.of(location)
            .map(Location::getCountry)
            .filter(
                country ->
                    CountryCodeType.ISO.toString().equalsIgnoreCase(country.getCountryCodeType()))
            .filter(country -> !Strings.isNullOrEmpty(country.getCountryCodeValue()))
            .isPresent())
            && (context
            .getTransactionLocationAddInfoList()
            .stream()
            .filter(
                locationAdditionalInfo1 ->
                    locationAdditionalInfo1
                        .getIdentifierValue()
                        .equalsIgnoreCase(location.getIdentifierValue())
                        && !locationAdditionalInfo1.isResolvedCountry())
            .findFirst()
            .isPresent()));
    }
}