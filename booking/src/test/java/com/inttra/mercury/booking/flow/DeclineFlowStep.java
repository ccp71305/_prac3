package com.inttra.mercury.booking.flow;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.service.BookingResult;
import com.inttra.mercury.booking.service.BookingService;

public class DeclineFlowStep extends FlowStep<DeclineReplaceMessage>{

	public DeclineFlowStep(FlowTest test, FlowStepConfig config) {
		super(test, config);
	}

	@Override
	public void applyDefaults(DeclineReplaceMessage message) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public Class<DeclineReplaceMessage> getMessageClass() {
		return DeclineReplaceMessage.class;
	}

	@Override
	public BookingResult sendMessage(InttraPrincipal actor, DeclineReplaceMessage message) throws Exception {
		return injector.getInstance(BookingService.class).decline(actor, message, config.getChannel(), config.getMetaData());
	}

}
