package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.service.BookingValidationException;
import com.inttra.mercury.booking.util.MetaData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;

import java.util.List;

/**
 * A no-op implementation of the OutboundService for use in dev
 * environments.
 */
public class DummyOutboundService implements OutboundService {

	private static final Logger logger = LoggerFactory.getLogger(DummyOutboundService.class);
	
	@Override
	public void processOutbound(Contract inputContract, EnrichedAttributes enrichedAttributes) {
		logger.info("OutboundService disabled, not handling processBookingOutbound()");
	}

	@Override
	public void processInternalError(Contract inputContract, EnrichedAttributes enrichedAttributes, InternalException exception, MetaData metaData) {
		logger.info("OutboundService disabled, not handling processInternalError()");
	}

	@Override
	public void processValidationErrors(Contract inputContract, EnrichedAttributes enrichedAttributes, List list, MetaData metaData) {
		logger.info("OutboundService disabled, not handling processValidationErrors()");
	}

}
