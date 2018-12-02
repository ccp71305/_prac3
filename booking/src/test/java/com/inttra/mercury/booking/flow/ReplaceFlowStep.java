package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;

public class ReplaceFlowStep extends DeclineFlowStep {

	public ReplaceFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}

	@Override
	public BookingResult sendMessage(InttraPrincipal actor, DeclineReplaceMessage message) throws Exception {
		return injector.getInstance(BookingService.class).replace(actor, message, config.getChannel(), config.getMetaData());
	}	

}
