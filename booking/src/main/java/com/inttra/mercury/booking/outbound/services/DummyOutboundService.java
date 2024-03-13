package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.model.ValidationMessage;
import com.inttra.mercury.booking.outbound.resources.WatermillReprocessOutboundRequest;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.subscription.model.Action;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.Collections;
import java.util.List;

/**
 * A no-op implementation of the OutboundService for use in dev
 * environments.
 */
public class DummyOutboundService implements OutboundService {

	private static final Logger logger = LoggerFactory.getLogger(DummyOutboundService.class);

    @Override
    public void processOutbound(Booking booking, MetaData metaData, List<ValidationError> errors) {
        logger.error("OutboundService disabled, not handling processOutbound()");
    }

    @Override
	public void processBusinessErrors(Contract inputContract, EnrichedAttributes enrichedAttributes,
                                      MultivaluedHashMap<String, ValidationMessage> list, MetaData metaData) {
		logger.error("OutboundService disabled, not handling processBusinessErrors()");
	}

    @Override
    public void processTransformationErrors(MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData) {
        logger.error("OutboundService disabled, not handling transformationErrors()");
    }

    @Override
    public void processInternalError(Contract inputContract, InternalException exception, MetaData metaData) {
        logger.error("OutboundService disabled, not handling processBookingOutbound()");
    }

    @Override
    public BookingDetail getBookingDetail(InttraPrincipal actor, String inttraReferenceNumber, Integer versionNumber) {
        logger.error("OutboundService disabled, not handling getBookingDetail()");
        return null;
    }

	@Override
	public List<Action> reprocessOutbound(String inttraReferenceNumber, String sequenceNumber, String subscriptionHashKey, Integer inttraCompanyId,
			String rootWorkflowId, String parentWorkflowId, String workflowId) {
        return Collections.emptyList();
	}
    
	@Override
    public List<Action> reprocessEmail(String inttraReferenceNumber, String sequenceNumber, Integer inttraCompanyId, String email) {
		return Collections.emptyList();
	}
    
    @Override
    public boolean processPartnerIntegrationSubscriptions(String bookingId, String sequenceNumber, Integer piInttraCompanyId) {
        return true;
    }

    @Override
    public String batchReprocessWatermillOutbound(List<WatermillReprocessOutboundRequest> input) {
        return null;
    }


}
