package com.inttra.mercury.booking.outbound.model;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.google.common.base.Strings;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.Location;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.referencedata.model.ContainerType;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@DynamoDBDocument
public class EnrichedAttributes {

    private List<LocationAdditionalInfo> transactionLocationInfoList = new ArrayList<>();
    private List<TransactionParty> transactionPartyList = new ArrayList<>();
    private List<PackageType> packageTypeList = new ArrayList<>();
    private List<ContainerType> containerTypeList = new ArrayList<>();
    private boolean bookingWithMigratedParties;
    private MultiVersionAttributes multiVersionAttributes = new MultiVersionAttributes();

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

    @JsonIgnore
    @DynamoDBIgnore
    public Optional<LocationAdditionalInfo> getLocationAdditionalInfoForLocation(Location location) {
        if(location != null && transactionLocationInfoList != null && !transactionLocationInfoList.isEmpty()) {
          return transactionLocationInfoList.stream()
              .filter(locationAdditionalInfo -> isMatch(locationAdditionalInfo, location)).findFirst();
        }
        return Optional.empty();
    }

    @JsonIgnore
    @DynamoDBIgnore
    private boolean isMatch(LocationAdditionalInfo locationAdditionalInfo, Location location) {
        boolean result = false;
        if(locationAdditionalInfo != null && location != null) {
            // Compare Location Identifier & LocationType
            result = compareEnumForNull(location.getLocationType(), locationAdditionalInfo.getLocationType())
                && compareEnumForNull(location.getIdentifierType(), locationAdditionalInfo.getLocationIdentifierType())
                && Strings.nullToEmpty(location.getIdentifierValue()).equals(Strings.nullToEmpty(locationAdditionalInfo.getIdentifierValue()));
            // if Country is present, check country
            /*if(result && location.getCountry() != null && location.getCountry().getCountryCodeValue() != null ) {
                result = result && Strings.nullToEmpty(location.getCountry().getCountryCodeValue()).equals(Strings.nullToEmpty(locationAdditionalInfo.getCountryIdentifierValue()));
            }*/
        }
        return result;
    }

    @JsonIgnore
    @DynamoDBIgnore
    public TransactionParty getResolvedParty(PartyRole partyRole) {
        if(transactionPartyList != null) {
            return transactionPartyList.stream().filter(party -> partyRole.equals(party.calcPartyRole()))
                .findFirst().orElse(null);
        }
        return null;
    }

    @JsonIgnore
    @DynamoDBIgnore
    private boolean compareEnumForNull(Enum one, Enum two) {
        if(one == null && two == null) {
            return true;
        }
        boolean result = one == two;
        return result;
    }


}
