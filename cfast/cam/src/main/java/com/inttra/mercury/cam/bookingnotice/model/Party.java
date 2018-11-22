package com.inttra.mercury.cam.bookingnotice.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamoDBDocument
public class Party {
    private String partyType;
    private String partyName;
    private String partnerAlias;
    private Integer inttraCompanyId;
}
