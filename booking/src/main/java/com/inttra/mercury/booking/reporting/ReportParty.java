package com.inttra.mercury.booking.reporting;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import lombok.Data;

@Data
public class ReportParty {

    private String inttraCompanyId;

    private String partyAlias;

    private String partyName;

    private String partyScac;

    public ReportParty(TransactionParty transactionParty) {
        if (transactionParty != null) {
            this.inttraCompanyId = transactionParty.getPartyId();
            this.partyAlias = transactionParty.getPartyAlias();
            this.partyName = transactionParty.getPartyName();
            this.partyScac = transactionParty.getPartyScac();
        }
    }
}
