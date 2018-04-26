package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBIgnore;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@DynamoDBDocument
@AllArgsConstructor
@Builder
public class LocationAdditionalInfo {
	@DynamoDBTypeConvertedEnum
    private LocationType locationType;
    private Geography geography;
    private Country country;
    private String identifierValue;
    private String countryIdentifierValue;

    @DynamoDBIgnore
    public boolean isResolved(){
        if(this.getLocationType() != null
                && this.geography != null
                && this.geography.getLocationId() != null) {
            return true;
        }
        else{
            return false;
        }
    }
    
    @DynamoDBIgnore
    public boolean isResolvedCountry(){
        if(this.country != null
                && this.country.getId() != null) {
            return true;
        }
        else{
            return false;
        }
    }
}