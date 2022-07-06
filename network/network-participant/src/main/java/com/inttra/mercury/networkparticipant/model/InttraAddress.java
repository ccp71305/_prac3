package com.inttra.mercury.networkparticipant.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InttraAddress {

    private Long addressId;
    private String addressLine1;
    private String addressLine2;
    private String addressLine3;
    private String country;
    private String state;
    private String city;
    private String postalCode;
    private Integer geoArea;

}
