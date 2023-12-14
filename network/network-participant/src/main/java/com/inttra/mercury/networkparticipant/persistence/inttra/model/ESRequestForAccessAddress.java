package com.inttra.mercury.networkparticipant.persistence.inttra.model;

import lombok.Builder;
import lombok.Data;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Data
@Builder
public class ESRequestForAccessAddress {

    @NotNull
    private Long requestForAccessId;

    @NotNull
    private Long addressId;

    @Size(max = 128)
    private String description;

    @Size(max = 80)
    private String addressLine1;

    @Size(max = 80)
    private String addressLine2;

    @Size(max = 80)
    private String addressLine3;

    @Size(max = 70)
    private String cityName;

    @Size(max = 70)
    private String stateName;

    @Size(max = 70)
    private String countryName;

    @Size(max = 35)
    private String postalCode;

    @Size(max = 4)
    private String timeZone;

    @Size(max = 80)
    private String officeHours;

    @Size(max = 20)
    private String addressType;


}
