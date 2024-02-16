package com.inttra.mercury.bl.elasticsearch.query;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface Record {
	@JsonIgnore
	String getId();
}
