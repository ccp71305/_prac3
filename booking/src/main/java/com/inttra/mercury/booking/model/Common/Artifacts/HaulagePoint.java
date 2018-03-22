package com.inttra.mercury.booking.model.Common.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.request.artifacts.BRHaulageDate;
import com.inttra.mercury.booking.model.request.artifacts.BRHaulageParty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
public class HaulagePoint {
    private HaulageParty haulageParty;

    private List<HaulageDate> dates = new ArrayList<>();
}
