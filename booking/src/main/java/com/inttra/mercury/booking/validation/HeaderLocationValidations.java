package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationIdentifier;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.request.artifacts.BRTransactionLocation;
import com.inttra.mercury.booking.model.request.types.BRTransactionLocationType;
import com.inttra.mercury.booking.networkservices.alias.model.Alias;
import com.inttra.mercury.booking.util.MessageSupport;
import lombok.NoArgsConstructor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;
import java.util.Iterator;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType.UNLOC;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType.PartnerAlias;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType.PlaceOfDelivery;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType.PlaceOfReceipt;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType.PlaceOfPayment;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType.BLReleaseOffice;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType.GoodsOrigin;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType.RequestedTransshipmentLocation;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType.BookingOffice;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType.ProhibitedTransshipmentLocation;

@NoArgsConstructor
public class HeaderLocationValidations {
    private static final MessageSupport messages = new MessageSupport("LocationValidations");
    private HashMap<LocationType,String> userFriendlyLocationNames;

    public List<ValidationError> executeHeaderLocationRules(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();

        this.userFriendlyLocationNames = new HashMap<LocationType, String>()
        {{
            put(PlaceOfReceipt,"Place of Receipt");
            put(PlaceOfDelivery, "Place of Delivery");
            put(PlaceOfPayment, "Place of Payment");
            put(BLReleaseOffice,"BL Release Office");
            put(GoodsOrigin, "Goods Origin");
            put(RequestedTransshipmentLocation,"Requested Transshipment Location");
            put(BookingOffice,"Booking Office");
            put(ProhibitedTransshipmentLocation,"Prohibited Transshipment Location");
        }};

        //To do - Other International languages

        if (contract == null
                || context == null
<<<<<<< HEAD
                || bookingRequestContract.getTransactionLocations() == null
                || bookingRequestContract.getTransactionLocations().isEmpty()
                ) {
            return errors;
        }
        comparePlaceOfReceiptPlaceOfDelivery(bookingRequestContract,errors);
        checkLocationTypeCount(bookingRequestContract,errors);
        placeOfReceiptIsRequired(bookingRequestContract,errors);
        placeOfDeliveryIsRequired(bookingRequestContract,errors);
        //validateResolvedLocationIdentifiers(bookingRequestContract,errors, context);
=======
                || contract == null
                || contract.getTransaction() == null
                || contract.getTransaction().getTransactionLocationIdentifiers() == null
                || contract.getTransaction().getTransactionLocationIdentifiers().isEmpty()
                ) {
            return errors;
        }
        comparePlaceOfReceiptPlaceOfDelivery(contract,errors);
        checkLocationTypeCount(contract,errors);
        placeOfReceiptIsRequired(contract,errors);
        placeOfDeliveryIsRequired(contract,errors);
        validateResolvedLocationIdentifiers(contract,errors, context);
>>>>>>> used LocationIdentifier Class instead of BRTransactionLocation
        return errors;
    }

    //200031 -- Error Code
    private void comparePlaceOfReceiptPlaceOfDelivery(Contract contract, List<ValidationError> errors) {
        String placeOfReceipt = null;
        String placeOfDelivery = null;
<<<<<<< HEAD
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        List<BRTransactionLocation> allPlaceOfReceipt = getSpecificLocationType(brTransactionLocations, PlaceOfReceipt);
        List<BRTransactionLocation> allPlaceOfDelivery = getSpecificLocationType(brTransactionLocations, PlaceOfDelivery);
=======
        List<LocationIdentifier> locationIdentifiers = contract.getTransaction().getTransactionLocationIdentifiers();
        List<LocationIdentifier> allPlaceOfReceipt = getSpecificLocationType(locationIdentifiers, PlaceOfReceipt);
        List<LocationIdentifier> allPlaceOfDelivery = getSpecificLocationType(locationIdentifiers, PlaceOfDelivery);
>>>>>>> used LocationIdentifier Class instead of BRTransactionLocation
        if(allPlaceOfReceipt.size() == 1) {
            placeOfReceipt = allPlaceOfReceipt.get(0).getIdentifierValue();
        }
        if(allPlaceOfDelivery.size() == 1) {
            placeOfDelivery = allPlaceOfDelivery.get(0).getIdentifierValue();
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
<<<<<<< HEAD
    private void checkLocationTypeCount(BookingRequestContract bookingRequestContract, List<ValidationError> errors) {
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        for (BRTransactionLocationType brTransactionLocationType : BRTransactionLocationType.values()) {
            if(!(ProhibitedTransshipmentLocation == brTransactionLocationType)
                    && !(RequestedTransshipmentLocation == brTransactionLocationType)) {
                if (getLocationTypeCount(brTransactionLocations, brTransactionLocationType) > 1) {
=======
    private void checkLocationTypeCount(Contract contract, List<ValidationError> errors) {

        List<LocationIdentifier> locationIdentifiers = contract.getTransaction().getTransactionLocationIdentifiers();
        for (LocationType locationType : LocationType.values()) {

            if(!(ProhibitedTransshipmentLocation == locationType)
                    && !(RequestedTransshipmentLocation == locationType)) {
                if (getLocationTypeCount(locationIdentifiers, locationType) > 1) {
>>>>>>> used LocationIdentifier Class instead of BRTransactionLocation
                    errors.add(
                            new ValidationError(
                                    "LV-2",
                                    messages.resolveMessage(
                                            "LV-2",
                                            MessageSupport.newELContext("brTransactionLocationType", userFriendlyLocationNames.get(locationType)))));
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

    //200030 -- Error Code
<<<<<<< HEAD
    private void placeOfReceiptIsRequired(BookingRequestContract bookingRequestContract, List<ValidationError> errors) {
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        if (getSpecificLocationType(brTransactionLocations,PlaceOfReceipt).isEmpty()) {
=======
    private void placeOfReceiptIsRequired(Contract contract, List<ValidationError> errors) {
        List<LocationIdentifier> locationIdentifiers = contract.getTransaction().getTransactionLocationIdentifiers();
        if (getSpecificLocationType(locationIdentifiers,PlaceOfReceipt).isEmpty()) {
>>>>>>> used LocationIdentifier Class instead of BRTransactionLocation
            errors.add(
                    new ValidationError(
                            "LV-3",
                            messages.resolveMessage(
                                    "LV-3",
                                    MessageSupport.newELContext("PlaceOfReceipt", ""))));
        }
    }

    //200042 -- Error Code
<<<<<<< HEAD
    private void placeOfDeliveryIsRequired(BookingRequestContract bookingRequestContract, List<ValidationError> errors) {
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        if (getSpecificLocationType(brTransactionLocations,PlaceOfDelivery).isEmpty()) {
=======
    private void placeOfDeliveryIsRequired(Contract contract, List<ValidationError> errors) {
        List<LocationIdentifier> locationIdentifiers = contract.getTransaction().getTransactionLocationIdentifiers();
        if (getSpecificLocationType(locationIdentifiers,PlaceOfDelivery).isEmpty()) {
>>>>>>> used LocationIdentifier Class instead of BRTransactionLocation
            errors.add(
                    new ValidationError(
                            "LV-4",
                            messages.resolveMessage(
                                    "LV-4",
                                    MessageSupport.newELContext("PlaceOfDelivery", ""))));
        }
    }

    //215020 -- Error Code for invalid UNLOC Code
    //221023 -- Error Code for invalid Alias
<<<<<<< HEAD
    private void invalidUNLoc(BookingRequestContract bookingRequestContract, List<ValidationError> errors, ValidationContext context) {
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        Set<BRTransactionLocationType> validSet
                = new HashSet<BRTransactionLocationType>
=======
    private void validateResolvedLocationIdentifiers(Contract contract, List<ValidationError> errors, ValidationContext context) {
        List<LocationIdentifier> locationIdentifiers = contract.getTransaction().getTransactionLocationIdentifiers();
        Set<LocationType> validSet
                = new HashSet<LocationType>
>>>>>>> used LocationIdentifier Class instead of BRTransactionLocation
                (Arrays.asList(
                        BLReleaseOffice,
                        GoodsOrigin,
                        PlaceOfReceipt,
                        PlaceOfDelivery,
                        ProhibitedTransshipmentLocation,
                        RequestedTransshipmentLocation,
                        BookingOffice));
        for (LocationType locationType : LocationType.values()) {
            if(validSet.contains(locationType)) {
                List<LocationIdentifier> currentlocationIdentifiers = getSpecificLocationType(locationIdentifiers, locationType);
                if(currentlocationIdentifiers.size() == 1 && currentlocationIdentifiers.get(0).getIdentifierType() != null) {
                    LocationIdentifierType identifierType = currentlocationIdentifiers.get(0).getIdentifierType();
                    String identifierValue = currentlocationIdentifiers.get(0).getIdentifierValue();
                    Set<LocationAdditionalInfo> resolvedLocations = new HashSet<>(context.getTransactionLocationAddInfoList());
                    String errorKey = "";
                    if (identifierType == UNLOC) {
                        errorKey="LV-5";
                    }
                    else if (identifierType == PartnerAlias) {
                        errorKey="LV-6";
                    }
                    if(resolvedLocations.isEmpty())
                    {
                        errors.add(
                                new ValidationError(
                                        errorKey,
                                        messages.resolveMessage(
                                                errorKey,
                                                MessageSupport.newELContext("brTransactionLocationType", userFriendlyLocationNames.get(locationType), "identifierValue",identifierValue ))));
                    }
                    else if (!resolvedLocations.isEmpty()) {
                        for (Iterator<LocationAdditionalInfo> iterator = resolvedLocations.iterator(); iterator.hasNext(); ) {
                            LocationAdditionalInfo locationAdditionalInfo = iterator.next();
                            if (locationAdditionalInfo.getLocationType().name().equals(locationType.name())) {
                                if (locationAdditionalInfo.getNetworkLocationId() == null) {
                                    errors.add(
                                            new ValidationError(
                                                    errorKey,
                                                    messages.resolveMessage(
                                                            errorKey,
                                                            MessageSupport.newELContext("brTransactionLocationType", userFriendlyLocationNames.get(locationType), "identifierValue", identifierValue))));
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
