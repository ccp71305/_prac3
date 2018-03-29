package com.inttra.mercury.booking.outbound.services;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;

public interface OutboundService {

	void processBookingOutbound(Contract inputContract, EnrichedAttributes enrichedAttributes);

	void process(Contract inputContract, EnrichedAttributes enrichedAttributes) throws Exception;

}