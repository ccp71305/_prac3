
package com.inttra.mercury.registration.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class RegAccessAddress {

    @JsonProperty(required = true)
    private String address1;
    private String address2;
    private String address3;
    @JsonProperty(required = true)
    private String city;
    private String stateOrProvince;
    @JsonProperty(required = true)
    private String country;
    private String postalCode;
}
