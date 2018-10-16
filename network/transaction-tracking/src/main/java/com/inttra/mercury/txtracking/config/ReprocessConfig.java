package com.inttra.mercury.txtracking.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

@Getter
@Setter
public class ReprocessConfig {
    @JsonProperty
    @NotEmpty
    private String queues;

    @JsonProperty
    @NotEmpty
    private String baseSQSUrl;

}
