package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.BaseParty;
import com.inttra.mercury.booking.model.Party;

public interface PartyLocator {

	Party getParty(Contract input);
	
}
