package com.inttra.mercury.booking.model.Common.Artifacts;

import com.fasterxml.jackson.annotation.JsonIgnore;

public interface TransactionReference {


    @JsonIgnore
	public String calcReferenceType();
	
	public String getReferenceValue();
	
}
