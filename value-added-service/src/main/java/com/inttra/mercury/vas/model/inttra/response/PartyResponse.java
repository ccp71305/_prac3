package com.inttra.mercury.vas.model.inttra.response;

import com.inttra.mercury.vas.model.inttra.PartyIdentificator;
import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A Party response represents a party information of the company that is associated with the commercial reference of a Quotation/Contract from Carrier
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "A Party response represents a party information of the company that is associated with the commercial reference of a Quotation/Contract from Carrier")
public class PartyResponse {

    private String id;

    private String carrierUniqueResponseId;

    private PartyIdentificator contractPartyIdentificator;

    private String contractPartyShortName;

    private String validityOfContract;

    private String contractOrTariffNumber;

    private ErrorResponse error;
}
