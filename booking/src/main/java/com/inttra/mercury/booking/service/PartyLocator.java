package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.Party;

public interface PartyLocator {

	Party getParty(Input input);
	
}
