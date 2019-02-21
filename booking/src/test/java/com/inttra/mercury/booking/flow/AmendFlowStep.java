package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;

import java.util.List;

public class AmendFlowStep extends RequestFlowStep {

	public AmendFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}

	@Override
	public BookingResult sendMessageDirect(InttraPrincipal actor, BookingRequestContract message) {
		message.setChannel(config.getChannel());
		return injector.getInstance(BookingService.class).amend(actor, message, config.getMetaData());
	}
	
	@Override
	public void applyDefaults(BookingRequestContract message) {
		List<BRReference> references = message.getReferences();
		references.removeIf(x -> BRReferenceType.INTTRAReferenceNumber == x.getReferenceType());
		if (config.isInttraReferenceNumberDefaulted()) {
			message.setInttraReference(test.getInttraReferenceNumber());
			references.add(new BRReference(BRReferenceType.INTTRAReferenceNumber, test.getInttraReferenceNumber()));
		}
	}
	
}
