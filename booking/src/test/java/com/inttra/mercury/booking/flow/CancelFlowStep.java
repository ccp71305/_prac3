package com.inttra.mercury.booking.flow;

import com.inttra.mercury.booking.model.CancelMessage;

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
		if (config.isInttraReferenceNumberDefaulted()) {
			message.setInttraReference(test.getInttraReferenceNumber());
		}
	}

}
