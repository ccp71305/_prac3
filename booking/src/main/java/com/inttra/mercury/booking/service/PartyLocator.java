package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Party;

public interface PartyLocator {

	Party getParty(BookingRequestContract input);
	
}
