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
	public void applyDefaults(CancelMessage message) {
		message.setCarrierReferenceNumber(config.getCarrierReferenceNumber() != null ? config.getCarrierReferenceNumber() : test.getCarrierReferenceNumber());
		message.setInttraReference(test.getInttraReferenceNumber());
		message.setShipmentId(test.getShipmentId());
	}

	@Override
	public BookingResult sendMessage(InttraPrincipal actor, CancelMessage message) throws Exception {
		return injector.getInstance(BookingService.class).cancel(actor, message, config.getChannel(), config.getMetaData());
	}

}
