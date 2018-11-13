package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;

public class AmendFlowStep extends RequestFlowStep {

	public AmendFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}

	@Override
	public BookingResult sendMessage(InttraPrincipal actor, BookingRequestContract message) {
		return injector.getInstance(BookingService.class).amend(actor, message, config.getChannel(), config.getMetaData());
	}
	
}
