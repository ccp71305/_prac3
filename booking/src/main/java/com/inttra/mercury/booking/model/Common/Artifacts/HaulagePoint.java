package com.inttra.mercury.booking.model.Common.Artifacts;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDBDocument
@Builder
public class HaulagePoint {
    private TransactionParty haulageParty;

    private List<HaulageDate> dates = new ArrayList<>();
}
