package com.inttra.mercury.oceanschedules.process.osInitialLoad.config;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class OceanSchedulesReporterConfig implements Serializable {

    @JsonProperty
    private S3Config s3Config;
}
