package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BillOfLadingStatusType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.BillOfLadingType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@DynamoDBDocument
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Document {
    private BillOfLadingType blType;
    private BillOfLadingStatusType blStatusType;
    private Integer quantity;
    private String houseBillNumber;
}
