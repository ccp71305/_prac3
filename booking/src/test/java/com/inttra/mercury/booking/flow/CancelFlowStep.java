package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;

public class CancelFlowStep extends FlowStep<CancelMessage> {

	public CancelFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}
	
	@Override
	public Class<CancelMessage> getMessageClass() {
		return CancelMessage.class;
	}
	
	@Override
	public BookingResult sendMessageDirect(InttraPrincipal actor, CancelMessage message) {
		message.setChannel(config.getChannel());
		return injector.getInstance(BookingService.class).cancel(actor, message, config.getMetaData());
	}

	@Override
	public void applyDefaults(CancelMessage message) {
		if (config.isInttraReferenceNumberDefaulted()) {
			message.setInttraReference(test.getInttraReferenceNumber());
		}
	}

}
