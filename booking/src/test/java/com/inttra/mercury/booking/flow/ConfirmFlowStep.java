package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.service.BookingResult;

public class ConfirmFlowStep extends PendingFlowStep {

	public ConfirmFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}
	
	@Override
	public BookingResult sendMessage(InttraPrincipal actor, ConfirmPendingMessage message) {
		return test.getBookingService().confirm(actor, message, config.getChannel(), config.getMetaData());
	}
	
}
