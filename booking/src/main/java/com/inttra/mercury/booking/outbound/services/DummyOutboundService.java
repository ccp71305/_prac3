package com.inttra.mercury.booking.outbound.services;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;

/**
 * A no-op implementation of the OutboundService for use in dev
 * environments.
 */
public class DummyOutboundService implements OutboundService {

	private static final Logger logger = LoggerFactory.getLogger(DummyOutboundService.class);
	
	@Override
	public void processBookingOutbound(Contract inputContract, EnrichedAttributes enrichedAttributes) {
		logger.info("OutboundService disabled, not handling processBookingOutbound()");
	}

	@Override
	public void process(Contract inputContract, EnrichedAttributes enrichedAttributes) throws Exception {
		logger.info("OutboundService disabled, not handling process()");
	}


}
