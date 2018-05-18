package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.util.MetaData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;

import java.util.List;
import java.util.Map;

/**
 * A no-op implementation of the OutboundService for use in dev
 * environments.
 */
public class DummyOutboundService<T extends Contract> implements OutboundService<T> {

	private static final Logger logger = LoggerFactory.getLogger(DummyOutboundService.class);
	
	@Override
	public void processOutbound(T inputContract, EnrichedAttributes enrichedAttributes,
								Channel channel, EmailReferences emailReferences) {
		logger.info("OutboundService disabled, not handling processBookingOutbound()");
	}

	@Override
	public void processInternalError(T inputContract, EnrichedAttributes enrichedAttributes,
									 InternalException exception, MetaData metaData) {
		logger.info("OutboundService disabled, not handling processInternalError()");
	}

	@Override
	public void processBusinessErrors(T inputContract, EnrichedAttributes enrichedAttributes,
									  Map<String, String> list, MetaData metaData) {
		logger.info("OutboundService disabled, not handling processBusinessErrors()");
	}

}
