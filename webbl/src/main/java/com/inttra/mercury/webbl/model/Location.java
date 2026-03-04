package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.webbl.model.types.LocationIdentifierType;
import com.inttra.mercury.webbl.model.types.LocationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
@DynamoDbBean
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Location {

    private LocationType locationType;

    private List<LocationDate> locationDates;

    private LocationIdentifierType identifierType;

    private String identifierValue;

    private String city;

    private String subdivision;

    private Country country;

}
