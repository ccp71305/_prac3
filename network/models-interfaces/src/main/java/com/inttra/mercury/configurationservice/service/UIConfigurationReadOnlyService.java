package com.inttra.mercury.configurationservice.service;

import java.util.Map;

public interface UIConfigurationReadOnlyService {

    Map<String, String> getNamedConfiguration(String configurationName);

    Map<String, String> getAllConfigurations();
}
