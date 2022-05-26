package com.inttra.mercury.shippinginstruction.model.Common;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;


@DynamoDBDocument
@Data
@NoArgsConstructor
@ApiModel(description = "The payload model for Update Shipping Instruction.")
public class SIUpdateRequest {
    private SIDraft siDraft;
    private String siDraftID;
    private String draftID;
}
