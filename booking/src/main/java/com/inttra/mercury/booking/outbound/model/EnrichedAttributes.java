package com.inttra.mercury.booking.outbound.model;

import com.inttra.mercury.booking.model.Common.Artifacts.LocationNetworkInfo;
import java.util.ArrayList;
import java.util.List;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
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
public class EnrichedAttributes {

    private List<LocationAdditionalInfo> transactionLocationInfoList = new ArrayList<>();
    private List<TransactionParty> transactionPartyList = new ArrayList<>();
    private List<PackageType> packageTypeList = new ArrayList<>();
    private LocationNetworkInfo locationNetworkInfo = new LocationNetworkInfo();

    public void addTransactionLocationInfo(LocationAdditionalInfo locationAdditionalInfo){
        if(this.transactionLocationInfoList == null){
            this.transactionLocationInfoList = new ArrayList<>();
        }
        this.transactionLocationInfoList.add(locationAdditionalInfo);
    }

    public void addTransactionParty(TransactionParty party){
        this.transactionPartyList.add(party);
    }

    public void addPackageType(PackageType packageType){
        if(this.packageTypeList == null){
            this.packageTypeList =  new ArrayList<>();
        }
        this.packageTypeList.add(packageType);
    }


}
