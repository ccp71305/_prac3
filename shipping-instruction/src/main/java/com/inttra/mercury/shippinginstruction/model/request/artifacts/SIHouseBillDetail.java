package com.inttra.mercury.shippinginstruction.model.request.artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.inttra.mercury.shippinginstruction.model.Common.Artifacts.TransactionParty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import java.util.List;

@Data
@NoArgsConstructor
@DynamoDBDocument
@Builder
@AllArgsConstructor
public class SIHouseBillDetail {
    private String houseBillNumber;
    private String carrierBookingNumber;

    @Valid
    private List<SIManifestFilingDetail> manifestFilingDetails;

    @Valid
    private List<TransactionParty> parties;
}
