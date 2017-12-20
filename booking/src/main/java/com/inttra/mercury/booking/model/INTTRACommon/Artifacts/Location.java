package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBDocument;

import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBTypeConvertedEnum;
import com.inttra.mercury.booking.model.Common.Types.CountryCodeType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationIdentifierType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@EqualsAndHashCode
@DynamoDBDocument
public class Location {

  private LocationIdentifierType identifierType;

  private String identifierValue;

  private String city;

  private String subdivision;

  @DynamoDBTypeConvertedEnum private CountryCodeType countryCodeType;

  private String countryCodeValue;

  private String countryName;

  private String locationSystemLiteral;

}
