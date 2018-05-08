package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;

import java.util.List;

public interface OutboundService<T extends Contract> {

	public void processOutbound(T inputContract, EnrichedAttributes enrichedAttributes);

	public void processValidationErrors(T inputContract, EnrichedAttributes enrichedAttributes,
										List<ValidationError> errors, MetaData metaData);

	public void processInternalError(T inputContract, EnrichedAttributes enrichedAttributes,
									 InternalException exception, MetaData metaData);

}