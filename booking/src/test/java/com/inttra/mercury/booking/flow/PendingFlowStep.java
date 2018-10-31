package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.service.BookingResult;

import java.util.List;

public class PendingFlowStep extends FlowStep<ConfirmPendingMessage> {

	public PendingFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}
	
	@Override
	public Class<ConfirmPendingMessage> getMessageClass() {
		return ConfirmPendingMessage.class;
	}

	@Override
	public void applyDefaults(ConfirmPendingMessage message) {
		message.setCarrierReferenceNumber(config.getCarrierReferenceNumber() != null ? config.getCarrierReferenceNumber() : test.getCarrierReferenceNumber());
		message.setInttraReference(test.getInttraReferenceNumber());
		List<BCReference> references = message.getReferences();
		references.removeIf(x -> String.valueOf(BCReferenceType.ShipperReferenceNumber).equals(x.getReferenceType()));
		references.removeIf(x -> String.valueOf(BCReferenceType.INTTRAReferenceNumber).equals(x.getReferenceType()));
		references.add(new BCReference(BCReferenceType.INTTRAReferenceNumber, test.getInttraReferenceNumber()));
		references.add(new BCReference(BCReferenceType.ShipperReferenceNumber, config.getShipperReferenceNumber() != null ? config.getShipperReferenceNumber() : test.getShipperReferenceNumber()));
	}

	@Override
	public BookingResult sendMessage(InttraPrincipal actor, ConfirmPendingMessage message) throws Exception {
		return test.getBookingService().pending(actor, message, config.getChannel(), config.getMetaData());
	}

}
