package com.inttra.mercury.booking.service;

import javax.inject.Inject;

import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;

public class BookingAuthorizer {
	
	private static final MessageSupport messages = new MessageSupport("BookingAuthorizer");
	
	private PlatformService platformService;
	
	@Inject
	public BookingAuthorizer(PlatformService platformService) {
		this.platformService = platformService;
	}

	/**
	 * Raise a SecurityException if the actor is not authorized for perform the 
	 * work specified for the supplied ValidationContext and Input.
	 */
	public void checkAccess(ValidationContext context, Input input) throws SecurityException {
		BookingAction action = input.getAction();
		if (action.isCarrierAction()) {
			checkCarrierAccess(context, input);
		}
		else {
			checkCounterpartyAccess(context, input);
		}
	}
	
	void checkCarrierAccess(ValidationContext context, Input input) throws SecurityException {
	}
	
	void checkCounterpartyAccess(ValidationContext context, Input input) throws SecurityException {
		
		switch (input.getAction()) {

		case REQUEST:

			// #285: booker needs to be activated to submit bookings to the carrier
			if (!platformService.bookingRelationshipExists(context.getCarrier().getPartyId(), context.getSubmitter().getPartyId())) {
				throw new SecurityException(messages.resolveMessage("285", MessageSupport.newELContext("context", context, "input", input)));
			}
			break;
			
		case AMEND:

			// #287: An amendment may only be submitted by one of the Booker Party, The Shipper Party or the Forwarder Party as established in the Booking Request. 
			if (!context.isActorAssociatedWithCounterParty()) {
				throw new SecurityException(messages.resolveMessage("287", MessageSupport.newELContext("context", context, "input", input)));
			}
			break;
			
		case CANCEL:

			// #288: A cancellation may only be submitted by one of the Booker Party, The Shipper Party or the Forwarder Party as established in the Booking Request 
			if (!context.isActorAssociatedWithCounterParty()) {
				throw new SecurityException(messages.resolveMessage("288", MessageSupport.newELContext("context", context, "input", input)));
			}
			break;
			
		default:
			break;
		}
		
	}

}
