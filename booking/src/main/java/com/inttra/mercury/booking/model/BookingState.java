package com.inttra.mercury.booking.model;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum BookingState {
	
	REQUESTED(true),
	PENDING(true),
	CONFIRMED(true),
	AMENDED(true),
	DECLINED(false),
	CANCELLED(false),
	REPLACED(false);
	
	private boolean active;
	
	BookingState(boolean active) {
		this.active = active;
	}
	
	public boolean isActive() {
		return active;
	}
	
	public static final Set<BookingState> ACTIVE = Arrays.stream(values()).filter(x -> x.isActive()).collect(Collectors.toSet());
	
	public static final Set<BookingState> INACTIVE = Arrays.stream(values()).filter(x -> !x.isActive()).collect(Collectors.toSet());
	
}
