package com.inttra.mercury.booking.flow;

import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.service.BookingDisposition;
import com.inttra.mercury.booking.util.MetaData;

import java.util.List;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class FlowStepConfig {
	private Channel channel = Channel.WEB;
	private String resource;
	private BookingDisposition expectedDisposition = BookingDisposition.APPLIED;
	private BookingState expectedState;
	private BookingState action;
	private MetaData metaData;
	private List<String> expectedErrors;
	private List<ExpectedEmailOutput> expectedEmailOutputs;
	private List<ExpectedEdiOutput> expectedEdiOutputs;
	private boolean inttraReferenceNumberDefaulted = true;
	private boolean shouldProcessNonInttraBooking = true;
}
