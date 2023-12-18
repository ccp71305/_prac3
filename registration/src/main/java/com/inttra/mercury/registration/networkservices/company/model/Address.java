package com.inttra.mercury.registration.networkservices.company.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Address {

    @Valid
    @NotNull
    private String addressLine1;

    private String addressLine2;

    private String addressLine3;

    private String cityName;

    private String countryCode;

    private String postalCode;
}
