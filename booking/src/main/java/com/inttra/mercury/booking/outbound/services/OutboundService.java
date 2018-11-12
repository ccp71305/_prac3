package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.networkservices.subscription.model.Action;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Map;

public interface OutboundService {

	public void processOutbound(Booking booking, MetaData metaData);
	
	public void processBusinessErrors(Contract inputContract, EnrichedAttributes enrichedAttributes,
									  MultivaluedHashMap<String, String> errors, MetaData metaData);

	public void processInternalError(Contract inputContract, InternalException exception, MetaData metaData);

    public BookingDetail getBookingDetail(InttraPrincipal actor, String inttraReferenceNumber, Integer versionNumber);
    
    public List<Action> reprocessOutbound(String inttraReferenceNumber, String sequenceNumber, String subscriptionHashKey, String rootWorkflowId, String parentWorkflowId, String workflowId);

    public List<Action> reprocessEmail(String inttraReferenceNumber, String sequenceNumber, Integer inttraCompanyId, String email);
    
}