package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import com.inttra.mercury.booking.model.INTTRABookingRequest.Types.BRHaulagePartyType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Party;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class BRHaulageParty extends Party {

	private BRHaulagePartyType role;

}
