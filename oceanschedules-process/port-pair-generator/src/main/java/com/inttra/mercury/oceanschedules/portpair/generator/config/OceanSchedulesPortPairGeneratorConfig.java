package com.inttra.mercury.oceanschedules.portpair.generator.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Getter;
import lombok.Setter;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public class OceanSchedulesPortPairGeneratorConfig extends ApplicationConfiguration {

    @Getter
    @Setter
    PortPairGeneratorConfig portPairGeneratorConfig;

    @Valid
    @NotNull
    @Getter
    @Setter
    private S3Config s3Config;



}
