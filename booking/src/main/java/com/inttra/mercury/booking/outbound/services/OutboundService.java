package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.service.BookingValidationException;

public interface OutboundService {

	public void processBookingOutbound(Contract inputContract, EnrichedAttributes enrichedAttributes);

	public void process(Contract inputContract, EnrichedAttributes enrichedAttributes);

	public void processValidationErrors(BookingValidationException bookingvalidationException);

}