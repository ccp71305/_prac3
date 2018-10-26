package com.inttra.mercury.booking.outbound.email.converter;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public abstract class VariablesConverterSupport {

	private static final DateTimeFormatter processedTimeFormatter = DateTimeFormatter.ofPattern("EEEE, MMM dd, yyyy 'at' HH:mm z").withZone(ZoneId.of("GMT"));
	
    public static final String generateProcessedTime(Clock clock) {
    	return processedTimeFormatter.format(OffsetDateTime.now(clock));
    }

}
