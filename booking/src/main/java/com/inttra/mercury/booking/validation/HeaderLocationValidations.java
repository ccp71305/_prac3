package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionLocation;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionLocationType;
import com.inttra.mercury.booking.util.MessageSupport;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionLocationType.*;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.BookingRequestStateType.BookingCancellation;

public class HeaderLocationValidations {
    private static final MessageSupport messages = new MessageSupport("LocationValidations");

    private BookingDetailDao bookingDetailDao;

    @Inject
    public HeaderLocationValidations(BookingDetailDao bookingDao) {
        this.bookingDetailDao = bookingDetailDao;
    }
    //200031 -- Error Code
    public List<ValidationError> comparePlaceOfReceiptPlaceOfDelivery(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        List<BRTransactionLocation> brTransactionLocations = ((BookingRequestContract) contract).getTransaction().getTransactionLocations();
        String placeOfReceipt = getSpecificLocationType(brTransactionLocations,PlaceOfReceipt).iterator().next().getIdentifierValue();
        String placeOfDelivery = getSpecificLocationType(brTransactionLocations,PlaceOfDelivery).iterator().next().getIdentifierValue();
            if (placeOfReceipt.equals(placeOfDelivery)){
                errors.add(
                        new ValidationError(
                                "LV-1",
                                messages.resolveMessage(
                                        "LV-1",
                                        MessageSupport.newELContext("PlaceOfReceipt", placeOfReceipt, "PlaceOfDelivery", placeOfDelivery, "context", context))));
            }
        return errors;
    }
    //221020 -- Error Code
    public List<ValidationError> checkLocationTypeCount(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        List<BRTransactionLocation> brTransactionLocations = ((BookingRequestContract) contract).getTransaction().getTransactionLocations();
        for (BRTransactionLocationType brTransactionLocationType : BRTransactionLocationType.values()) {
            if(!(ProhibitedTransshipmentLocation == brTransactionLocationType)
                    && !(RequestedTransshipmentLocation == brTransactionLocationType)) {
                if (getLocationTypeCount(brTransactionLocations, brTransactionLocationType) > 1) {
                    errors.add(
                            new ValidationError(
                                    "LV-2",
                                    messages.resolveMessage(
                                            "LV-2",
                                            MessageSupport.newELContext("brTransactionLocationType", brTransactionLocationType, "context", context))));
                }
            }
        }
        return errors;
    }

    private long getLocationTypeCount(List<BRTransactionLocation> brTransactionLocations, BRTransactionLocationType brTransactionLocationType) {
        return brTransactionLocations.stream().filter(p -> p.getLocationType() == brTransactionLocationType).count();
    }

    private List<BRTransactionLocation> getSpecificLocationType(List<BRTransactionLocation> brTransactionLocations, BRTransactionLocationType brTransactionLocationType) {
        return brTransactionLocations.stream()
                .filter(p -> p.getLocationType() != null)
                .filter(p -> p.getLocationType().equals(brTransactionLocationType))
                .collect(Collectors.toList());
    }

    //200030 -- Error Code
    public List<ValidationError> placeOfReceiptIsRequired(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransaction().getTransactionLocations();
        if (getSpecificLocationType(brTransactionLocations,PlaceOfReceipt).isEmpty()
                && (!bookingRequestContract.getBookingState().equals(BookingCancellation))) {
            errors.add(
                    new ValidationError(
                            "LV-3",
                            messages.resolveMessage(
                                    "LV-3",
                                    MessageSupport.newELContext("PlaceOfReceipt", "","context", context))));
        }
        return errors;
    }

    //200042 -- Error Code
    public List<ValidationError> placeOfDeliveryIsRequired(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        BookingRequestContract bookingRequestContract = ((BookingRequestContract) contract);
        List<BRTransactionLocation> brTransactionLocations = bookingRequestContract.getTransaction().getTransactionLocations();
        if (getSpecificLocationType(brTransactionLocations,PlaceOfDelivery).isEmpty()
                && (!bookingRequestContract.getBookingState().equals(BookingCancellation))) {
            errors.add(
                    new ValidationError(
                            "LV-4",
                            messages.resolveMessage(
                                    "LV-4",
                                    MessageSupport.newELContext("PlaceOfDelivery", "","context", context))));
        }
        return errors;
    }
}
