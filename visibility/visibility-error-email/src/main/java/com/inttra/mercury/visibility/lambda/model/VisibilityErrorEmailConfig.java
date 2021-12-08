package com.inttra.mercury.visibility.lambda.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.mercury.config.ServiceDefinition;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class VisibilityErrorEmailConfig {
    private List<ServiceDefinition> serviceDefinitions;
}
