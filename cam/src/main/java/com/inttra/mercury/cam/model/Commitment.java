package com.inttra.mercury.cam.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public class Commitment {
    private RateType rateType;
    private Integer mqcsInTEUs;
    private String accountName;
}
