package com.inttra.mercury.webbl.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.webbl.model.types.CountryCodeType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@DynamoDbBean
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class Country {

    private CountryCodeType countryCodeType;

    private String countryCodeValue;

    private String countryName;
}
