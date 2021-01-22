package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import javax.validation.Valid;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.Common.Artifacts.Dimension;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class OutOfGaugeDetails {
	
	@Valid
    private Dimension length;
	
	@Valid
    private Dimension width;
	
	@Valid
    private Dimension height;
	
	@Valid
    private int numberOfTransportableUnits;
}
