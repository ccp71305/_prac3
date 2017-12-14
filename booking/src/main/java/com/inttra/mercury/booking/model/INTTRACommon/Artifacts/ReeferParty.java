package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;


import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class ReeferParty extends Party {

    private ReeferPartyRoleType role;
}
