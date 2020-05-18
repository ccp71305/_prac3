package com.inttra.mercury.vas.config;

import com.inttra.mercury.config.ApplicationConfiguration;
import lombok.Data;

import java.util.List;

@Data
public class ValueAddedServiceConfig extends ApplicationConfiguration {
    List<ExternalValueAddedServiceDefinition> externalVasServices;
}
