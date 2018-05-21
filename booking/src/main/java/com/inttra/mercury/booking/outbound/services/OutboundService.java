package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.exceptions.InternalException;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.util.MetaData;

import javax.ws.rs.core.MultivaluedHashMap;
import java.util.List;
import java.util.Map;

public interface OutboundService<T extends Contract> {

	public void processOutbound(T inputContract, EnrichedAttributes enrichedAttributes, Channel channel, EmailReferences emailReferences);

	public void processBusinessErrors(T inputContract, EnrichedAttributes enrichedAttributes,
									  MultivaluedHashMap<String, String> errors, MetaData metaData);

	public void processInternalError(T inputContract, EnrichedAttributes enrichedAttributes,
									 InternalException exception, MetaData metaData);

}