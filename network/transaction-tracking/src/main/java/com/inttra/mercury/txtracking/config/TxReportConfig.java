package com.inttra.mercury.txtracking.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.NotEmpty;

@Getter
@Setter
public class TxReportConfig {
    @JsonProperty
    @NotEmpty
    private String scheduledTime;

    @JsonProperty
    @NotEmpty
    private String sender;

    @JsonProperty
    @NotEmpty
    private String reportBucket;

}