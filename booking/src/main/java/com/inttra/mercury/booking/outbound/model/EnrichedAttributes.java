package com.inttra.mercury.booking.outbound.model;

import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.Party;
import java.util.ArrayList;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
// This class contains list(s) of attributes/enriched resolved during inbound.
// Will be used during outbound enrichment
public class EnrichedAttributes {

    private List<LocationAdditionalInfo> transactionLocationInfoList = new ArrayList<LocationAdditionalInfo>();
    private List<Party> transactionPartyList = new ArrayList<Party>();
    private String inttraReference;

    public void addTransactionLocationInfo(LocationAdditionalInfo locationAdditionalInfo){
        if(this.transactionLocationInfoList == null){
            this.transactionLocationInfoList = new ArrayList<LocationAdditionalInfo>();
        }
        this.transactionLocationInfoList.add(locationAdditionalInfo);
    }


    public void addTransactionParty(Party party){
        if(this.transactionPartyList == null){
            this.transactionPartyList = new ArrayList<Party>();
        }
        this.transactionPartyList.add(party);
    }

}
