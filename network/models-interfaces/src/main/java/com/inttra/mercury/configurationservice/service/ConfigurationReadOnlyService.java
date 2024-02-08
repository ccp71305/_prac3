package com.inttra.mercury.configurationservice.service;

import java.util.Map;

public interface ConfigurationReadOnlyService {

    Map<String, String> getNamedConfiguration(String configurationName);

    Map<String, String> getAllConfigurations();
}
