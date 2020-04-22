package com.inttra.mercury.booking.reporting;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class PartyReport {

    private String inttraCompanyId;

    private String partyAlias;

    private String partyName;

    private String partyScac;

    private PartyRole partyRole;

    private Address address;

    public PartyReport(TransactionParty transactionParty) {
        if (transactionParty != null) {
            this.inttraCompanyId = transactionParty.getPartyId();
            this.partyAlias = transactionParty.getPartyAlias();
            this.partyName = transactionParty.getPartyName();
            this.partyScac = transactionParty.getPartyScac();
            this.partyRole = transactionParty.calcPartyRole();
            this.address = transactionParty.getAddress();
        }
    }
}
