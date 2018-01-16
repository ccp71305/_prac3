package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts.BRTransactionLocation;
import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRTransactionLocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.util.MessageSupport;

import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;

public class HeaderLocationValidations {
    private static final MessageSupport messages = new MessageSupport("LocationValidations");

    private BookingDao bookingDao;

    @Inject
    public HeaderLocationValidations(BookingDao bookingDao) {
        this.bookingDao = bookingDao;
    }
    //200031 -- Error Code
    public List<ValidationError> comparePlaceOfReceiptPlaceOfDelivery(Contract contract, ValidationContext context) {
        List<ValidationError> errors = new ArrayList<>();
        List<BRTransactionLocation> brTransactionLocations = ((BookingRequestContract) contract).getTransaction().getTransactionLocations();
        String placeOfReceipt = getSpecificLocationType(brTransactionLocations,BRTransactionLocationType.PlaceOfReceipt);
        String placeOfDelivery = getSpecificLocationType(brTransactionLocations,BRTransactionLocationType.PlaceOfDelivery);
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
            if(!(BRTransactionLocationType.ProhibitedTransshipmentLocation == brTransactionLocationType)
                    && !(BRTransactionLocationType.RequestedTransshipmentLocation == brTransactionLocationType)) {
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

    private String getSpecificLocationType(List<BRTransactionLocation> brTransactionLocations, BRTransactionLocationType brTransactionLocationType) {
        return brTransactionLocations.stream().filter(p -> p.getLocationType() == brTransactionLocationType).iterator().next().getIdentifierValue();

    }

}
