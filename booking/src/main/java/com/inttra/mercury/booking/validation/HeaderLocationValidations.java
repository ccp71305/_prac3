package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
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
import static com.inttra.mercury.booking.model.request.types.BRTransactionLocationType.*;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType.BookingCancellation;

@NoArgsConstructor
public class HeaderLocationValidations {
    private static final MessageSupport messages = new MessageSupport("LocationValidations");
    private HashMap<BRTransactionLocationType,String> userFriendlyLocationNames;
    private Contract contract;

    public List<ValidationError> executeHeaderLocationRules(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);
        this.userFriendlyLocationNames = new HashMap<BRTransactionLocationType, String>()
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
        return errors;
    }

    //200031 -- Error Code
    private void comparePlaceOfReceiptPlaceOfDelivery(BookingRequestContract bookingRequestContract, List<ValidationError> errors) {
        String placeOfReceipt = null;
        String placeOfDelivery = null;
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        List<BRTransactionLocation> allPlaceOfReceipt = getSpecificLocationType(brTransactionLocations, PlaceOfReceipt);
        List<BRTransactionLocation> allPlaceOfDelivery = getSpecificLocationType(brTransactionLocations, PlaceOfDelivery);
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
    private void checkLocationTypeCount(BookingRequestContract bookingRequestContract, List<ValidationError> errors) {
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        for (BRTransactionLocationType brTransactionLocationType : BRTransactionLocationType.values()) {
            if(!(ProhibitedTransshipmentLocation == brTransactionLocationType)
                    && !(RequestedTransshipmentLocation == brTransactionLocationType)) {
                if (getLocationTypeCount(brTransactionLocations, brTransactionLocationType) > 1) {
                    errors.add(
                            new ValidationError(
                                    "LV-2",
                                    messages.resolveMessage(
                                            "LV-2",
                                            MessageSupport.newELContext("brTransactionLocationType", userFriendlyLocationNames.get(brTransactionLocationType)))));
                }
            }
        }
    }

    private long getLocationTypeCount(List<BRTransactionLocation> brTransactionLocations, BRTransactionLocationType brTransactionLocationType) {
        return brTransactionLocations.stream().filter(p -> p.getLocationType() == brTransactionLocationType).count();
    }

    private List<BRTransactionLocation> getSpecificLocationType(List<BRTransactionLocation> brTransactionLocations, BRTransactionLocationType brTransactionLocationType) {
        return brTransactionLocations.stream()
                .filter(p -> p.getLocationType() != null && p.getLocationType().equals(brTransactionLocationType))
                .collect(Collectors.toList());
    }

    //200030 -- Error Code
    private void placeOfReceiptIsRequired(BookingRequestContract bookingRequestContract, List<ValidationError> errors) {
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        if (getSpecificLocationType(brTransactionLocations,PlaceOfReceipt).isEmpty()) {
            errors.add(
                    new ValidationError(
                            "LV-3",
                            messages.resolveMessage(
                                    "LV-3",
                                    MessageSupport.newELContext("PlaceOfReceipt", ""))));
        }
    }

    //200042 -- Error Code
    private void placeOfDeliveryIsRequired(BookingRequestContract bookingRequestContract, List<ValidationError> errors) {
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        if (getSpecificLocationType(brTransactionLocations,PlaceOfDelivery).isEmpty()) {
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
    private void invalidUNLoc(BookingRequestContract bookingRequestContract, List<ValidationError> errors, ValidationContext context) {
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransactionLocations();
        Set<BRTransactionLocationType> validSet
                = new HashSet<BRTransactionLocationType>
                (Arrays.asList(
                        BLReleaseOffice,
                        GoodsOrigin,
                        PlaceOfReceipt,
                        PlaceOfDelivery,
                        ProhibitedTransshipmentLocation,
                        RequestedTransshipmentLocation,
                        BookingOffice));
        for (BRTransactionLocationType brTransactionLocationType : BRTransactionLocationType.values()) {
            if(validSet.contains(brTransactionLocationType)) {
                List<BRTransactionLocation> currentLocation = getSpecificLocationType(brTransactionLocations, brTransactionLocationType);
                if(currentLocation.size() == 1 && currentLocation.get(0).getIdentifierType() != null) {
                    LocationIdentifierType identifierType = currentLocation.get(0).getIdentifierType();
                    String identifierValue = currentLocation.get(0).getIdentifierValue();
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
                                                MessageSupport.newELContext("brTransactionLocationType", brTransactionLocationType, "identifierValue", identifierValue))));
                    }
                    else if (!resolvedLocations.isEmpty()) {
                        for (Iterator<LocationAdditionalInfo> iterator = resolvedLocations.iterator(); iterator.hasNext(); ) {
                            LocationAdditionalInfo locationAdditionalInfo = iterator.next();
                            if (locationAdditionalInfo.getLocationType().name().equals(brTransactionLocationType.name())) {
                                if (locationAdditionalInfo.getNetworkLocationId() == null) {
                                    errors.add(
                                            new ValidationError(
                                                    errorKey,
                                                    messages.resolveMessage(
                                                            errorKey,
                                                            MessageSupport.newELContext("brTransactionLocationType", brTransactionLocationType, "identifierValue", identifierValue))));
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
