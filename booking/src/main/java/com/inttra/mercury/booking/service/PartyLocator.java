package com.inttra.mercury.booking.service;

import java.util.Optional;

import com.inttra.mercury.booking.model.Input;

public interface PartyLocator {

	Optional<String> getParty(Input input);
	
}
