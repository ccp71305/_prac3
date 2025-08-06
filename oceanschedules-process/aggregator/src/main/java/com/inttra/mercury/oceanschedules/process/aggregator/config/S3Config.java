package com.inttra.mercury.oceanschedules.process.aggregator.config;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class S3Config {
    @NotNull
    @Size(min = 1)
    private String s3WorkspaceBucket;
    @NotNull
    @Size(min = 1)
    private String carrierCurrentPath;
    @NotNull
    @Size(min = 1)
    private String carrierFullPath;
    @NotNull
    @Size(min = 1)
    private String carrierDeltaPath;
    @Size(min = 1)
    private String mergedSchedulesPath;
}
