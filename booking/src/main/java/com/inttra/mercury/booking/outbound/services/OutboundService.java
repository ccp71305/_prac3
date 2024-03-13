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

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;

public interface OutboundService {

	public void processOutbound(Booking booking, MetaData metaData, List<ValidationError> errors);
	
	public void processBusinessErrors(Contract inputContract, EnrichedAttributes enrichedAttributes,
                                      MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData);

    public void processTransformationErrors(MultivaluedHashMap<String, ValidationMessage> errors, MetaData metaData);

	public void processInternalError(Contract inputContract, InternalException exception, MetaData metaData);

    public BookingDetail getBookingDetail(InttraPrincipal actor, String inttraReferenceNumber, Integer versionNumber);
    
    public List<Action> reprocessOutbound(String inttraReferenceNumber, String sequenceNumber, String subscriptionHashKey, Integer inttraCompanyId, String rootWorkflowId, String parentWorkflowId, String workflowId);

    public List<Action> reprocessEmail(String inttraReferenceNumber, String sequenceNumber, Integer inttraCompanyId, String email);
    
    public boolean processPartnerIntegrationSubscriptions(String bookingId, String sequenceNumber,Integer piInttraCompanyId);

    public String batchReprocessWatermillOutbound(List<WatermillReprocessOutboundRequest> input);
    
}
