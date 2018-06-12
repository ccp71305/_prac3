package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.util.MetaData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Map;

/**
 * A no-op implementation of the OutboundService for use in dev
 * environments.
 */
public class DummyOutboundService<T extends Contract> implements OutboundService<T> {

	private static final Logger logger = LoggerFactory.getLogger(DummyOutboundService.class);

    @Override
    public void processOutbound(Booking booking) {
        logger.info("OutboundService disabled, not handling processBookingOutbound()");
    }

    @Override
    public void processOutbound(Booking booking, MetaData metaData) {
        logger.info("OutboundService disabled, not handling processBookingOutbound()");
    }

    @Override
	public void processBusinessErrors(T inputContract, EnrichedAttributes enrichedAttributes,
									  MultivaluedHashMap<String, String> list, MetaData metaData) {
		logger.info("OutboundService disabled, not handling processBusinessErrors()");
	}

    @Override
    public void processInternalError(T inputContract, InternalException exception, MetaData metaData) {
        logger.info("OutboundService disabled, not handling processBookingOutbound()");
    }

    @Override
    public BookingDetail getBookingDetail(InttraPrincipal actor, String inttraReferenceNumber, Integer versionNumber) {
        logger.info("OutboundService disabled, not handling getBookingDetail()");
        return null;
    }

}
