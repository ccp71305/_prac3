package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import javax.inject.Inject;

public class BookingAuthorizer {

    private static final MessageSupport messages = new MessageSupport("BookingAuthorizer");

    private PlatformService platformService;

    @Inject
    public BookingAuthorizer(PlatformService platformService) {
        this.platformService = platformService;
    }

    /**
     * Raise a SecurityException if the actor is not authorized for perform the work specified for the
     * supplied ValidationContext and Contract.
     */
    public void checkAccess(ValidationContext context, Contract contract) throws SecurityException {
        BookingState action = contract.getBookingStateValue();
        if (action.isCarrierStatus()) {
            checkCarrierAccess(context, contract);
        } else {
            checkCounterpartyAccess(context, contract);
        }
    }

    void checkCarrierAccess(ValidationContext context, Contract contract) throws SecurityException {}

    void checkCounterpartyAccess(ValidationContext context, Contract contract)
        throws SecurityException {

        switch (contract.getBookingStateValue()) {
            case REQUEST:

                // #285: booker needs to be activated to submit bookings to the carrier
                if (!platformService.bookingRelationshipExists(
                    context.getCarrier().getPartyId(), context.getBooker().getPartyId())) {
                    throw new SecurityException(
                        messages.resolveMessage(
                            "285", MessageSupport.newELContext("context", context, "input", contract)));
                }
                break;

            case AMEND:

                // #287: An amendment may only be submitted by one of the Booker Party, The Shipper Party or
                // the Forwarder Party as established in the Booking Request.
                if (!context.isActorAssociatedWithCounterParty()) {
                    throw new SecurityException(
                        messages.resolveMessage(
                            "287", MessageSupport.newELContext("context", context, "input", contract)));
                }
                break;

            case CANCEL:

                // #288: A cancellation may only be submitted by one of the Booker Party, The Shipper Party
                // or the Forwarder Party as established in the Booking Request
                if (!context.isActorAssociatedWithCounterParty()) {
                    throw new SecurityException(
                        messages.resolveMessage(
                            "288", MessageSupport.newELContext("context", context, "input", contract)));
                }
                break;

            default:
                break;
        }
    }
}
