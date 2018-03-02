package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;

public interface TransactionReference {

    @DynamoDBIgnore
    @JsonIgnore
	public String calcReferenceType();
	
	public String getReferenceValue();
	
}
