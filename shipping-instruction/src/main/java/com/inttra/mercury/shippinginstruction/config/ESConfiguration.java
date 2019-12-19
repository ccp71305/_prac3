package com.inttra.mercury.shippinginstruction.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

@Getter
@Setter
public class ESConfiguration {
    @JsonProperty
    @NotEmpty
    private String endpointUrl;

    @JsonProperty
    @NotEmpty
    private String region;

    @JsonProperty
    @NotEmpty
    private String service;
}
