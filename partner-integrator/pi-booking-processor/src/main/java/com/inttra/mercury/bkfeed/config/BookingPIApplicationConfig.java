package com.inttra.mercury.bkfeed.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.common.listener.MQConfig;
import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

import javax.validation.constraints.NotNull;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
public class BookingPIApplicationConfig extends ApplicationConfiguration {
    @JsonProperty
    @NotNull
    private MQConfig mqPickupConfig;
}