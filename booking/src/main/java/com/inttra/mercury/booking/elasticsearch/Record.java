package com.inttra.mercury.booking.elasticsearch;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface Record {
	@JsonIgnore
	String getId();
}
