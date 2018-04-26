package com.inttra.mercury.booking.outbound.model;

import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBDocument
@EqualsAndHashCode(exclude={"transactionPartyList"}) // XXX fix this when the class hierarchy for Party is rationalized
// This class contains list(s) of attributes/enriched resolved during inbound.
// Will be used during outbound enrichment
public class EnrichedAttributes {

    private List<LocationAdditionalInfo> transactionLocationInfoList = new ArrayList<LocationAdditionalInfo>();
    @DynamoDBIgnore
    private List<Party> transactionPartyList = new ArrayList<Party>();
    private List<PackageType> packageTypeList = new ArrayList<PackageType>();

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

    public void addPackageType(PackageType packageType){
        if(this.packageTypeList == null){
            this.packageTypeList =  new ArrayList<PackageType>();
        }
        this.packageTypeList.add(packageType);
    }


}
