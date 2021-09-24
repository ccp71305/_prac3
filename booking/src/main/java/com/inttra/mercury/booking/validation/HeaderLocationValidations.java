package com.inttra.mercury.booking.validation;

import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.NoArgsConstructor;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


@NoArgsConstructor
public class HeaderLocationValidations {
    static final String ERROR_200030 = "200030";
	static final String ERROR_221020 = "221020";
	static final String ERROR_200031 = "200031";
	static final String ERROR_200042 = "200042";
	static final String ERROR_215020 = "215020";
	static final String ERROR_221023 = "221023";
	static final String ERROR_215023 = "215023";
	static final String ERROR_333333 = "333333";
	private static final MessageSupport messages = new MessageSupport("LocationValidations");

    public List<ValidationError> executeHeaderLocationRules(BookingRequestContract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        //To do - Other International languages
        if (contract == null || context == null) {
            return errors;
        }

        placeOfReceiptIsRequired(contract, errors);
        placeOfDeliveryIsRequired(contract, errors);
        comparePlaceOfReceiptPlaceOfDelivery(context, errors);
        checkLocationTypeCount(contract, errors);
        validateResolvedLocationIdentifiers(contract, errors, context);
        checkForValidHeaderLocations(contract, errors);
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
                if (getLocationTypeCount(contract.getTransactionLocations(), locationType) > 1) {
                    errors.add(ValidationError.builder(messages, ERROR_221020)
                    		.locationType(locationType.getDescription())
                    		.build());
                }
            }
        }
    }

    private long getLocationTypeCount(List<Location> locationList, LocationType locationType) {
        if(locationList != null && !locationList.isEmpty()) {
            return locationList.stream().filter(p -> locationType.equals(p.getLocationType())).count();
        }
        return 0;
    }

    private List<Location> getSpecificLocationType(List<Location> locationList, LocationType locationType) {
        if(locationList != null && !locationList.isEmpty()) {
            return locationList.stream()
                .filter(p -> locationType.equals(p.getLocationType()))
                .filter(l -> StringUtils.isNotBlank(l.getIdentifierValue()))
                .collect(Collectors.toList());
        }
        return Collections.emptyList();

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
        if (contract != null && getSpecificLocationType(contract.getTransactionLocations(),LocationType.PlaceOfReceipt).isEmpty()) {
            errors.add(ValidationError.builder(messages, ERROR_200030).build());
        }
    }

    //200042 -- Error Code
    private void placeOfDeliveryIsRequired(Contract contract, List<ValidationError> errors) {
        if (contract != null && getSpecificLocationType(contract.getTransactionLocations(),LocationType.PlaceOfDelivery).isEmpty()) {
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

        if(contract != null && contract.getTransactionLocations() != null) {
            for (Location location : contract.getTransactionLocations()) {
                if (validSet.contains(location.getLocationType())) {
                    if (!Strings.isNullOrEmpty(location.getIdentifierValue()) && !location.isResolvedLocation(location, context)) {
                        String errorKey = location.getIdentifierType() == LocationIdentifierType.UNLOC ? ERROR_215020 : ERROR_221023;
                        errors.add(ValidationError.builder(messages, errorKey)
                            .locationType(location.getLocationType().getDescription())
                            .identifierValue(location.getIdentifierValue())
                            .build());
                    }
                    if (location.getCountry() != null && StringUtils.isNotBlank(location.getCountry().getCountryCodeValue()) && !location.isResolvedCountry(location, context)) {
                        String errorKey = ERROR_215023;
                        errors.add(ValidationError.builder(messages, errorKey)
                            .locationType(location.getLocationType() == null ? "" : location.getLocationType().getDescription())
                            .identifierValue((location.getCountry() == null || location.getCountry().getCountryCodeValue() == null) ? "" : location.getCountry().getCountryCodeValue())
                            .build());
                    }
                }
            }
        }

    }
    
    
    private void checkForValidHeaderLocations(Contract contract, List<ValidationError> errors){
        List<Location> transactionLocations = contract.getTransactionLocations();
        if(transactionLocations != null & !transactionLocations.isEmpty()){
            for(Location location : transactionLocations){
                LocationType type = location.getLocationType();
                int lfc = type.getLocationFunctionCode();
                if(!LocationType.VALID_HEADER_LOCATIONS.contains(type)){
                    errors.add(ValidationError.builder(messages,ERROR_333333)                        
                        .locationFunctionCode(type.getLocationFunctionCode())
                        .build());
                }
            }
        }
    }
}
