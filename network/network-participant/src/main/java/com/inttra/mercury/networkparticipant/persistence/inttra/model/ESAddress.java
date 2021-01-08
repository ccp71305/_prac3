package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ESAddress {
    private String street1;
    private String street2;
    private String street3;
    private String postalCode;
    private String unlocCode;
    private String city;
    private String subDivision;
    private String countryName;
}
