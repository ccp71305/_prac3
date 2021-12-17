package com.inttra.mercury.vas.model.hapaglloyd;

import io.swagger.annotations.ApiModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Unique INTTRA party function identifiers.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "Unique INTTRA party function identifiers.")
public class PartyFunctions {
    private Integer shipper;

    private Integer forwarder;

    private Integer consignee;

    private Integer contractParty;

    private Integer notifyParty;

    private Integer additionalNotifyParty1;

    private Integer additionalNotifyParty2;
}

