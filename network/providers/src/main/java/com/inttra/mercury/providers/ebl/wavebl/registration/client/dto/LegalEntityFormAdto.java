package com.inttra.mercury.providers.ebl.wavebl.registration.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class LegalEntityFormAdto {
    private String name;
    private String email;
    private String phone;
    private String addressLine1;
    private String addressLine2;
    private String city;
    private String region;
    private String zipCode;
    private String country;
    private Byte[] logo;
}
