package com.inttra.mercury.oceanschedules.process.inbound.config;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.process.common.config.BaseAWSConfig;
import com.inttra.mercury.oceanschedules.process.common.eventhandler.EventHandlerConfig;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.validation.Valid;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class OceanSchedulesInboundProcessorConfiguration {

    @Valid
    @JsonProperty
    private List<ServiceDefinition> serviceDefinitions;

    @JsonProperty
    private BaseAWSConfig awsConfig;

    @JsonProperty
    private String s3WorkspaceBucket;

    @JsonProperty
    private String s3StagingPath;

    @JsonProperty
    private String s3LogPath;

    @JsonProperty
    private int portPairSchedulesPerFileLimit;

    @JsonProperty
    private EventHandlerConfig eventHandlerConfig;
}