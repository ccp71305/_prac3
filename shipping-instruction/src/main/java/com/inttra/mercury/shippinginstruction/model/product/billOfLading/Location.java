package com.inttra.mercury.shippinginstruction.model.product.billOfLading;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Location {
    private String locationType;

    private String city;

    private String identifierType;

    private String identifierValue;

    private String subdivision;

    private String countryCodeType;

    private String countryCodeValue;

    private String countryName;
}
