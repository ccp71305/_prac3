package com.inttra.mercury.cam.contract.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Commitment {

    @JsonProperty(value = "rateType")
    private RateType rateType;

    @JsonProperty(value = "mqcsInTEUs")
    private Integer mqcsInTEUs;

    @JsonProperty(value = "accountName")
    private String accountName;
}
