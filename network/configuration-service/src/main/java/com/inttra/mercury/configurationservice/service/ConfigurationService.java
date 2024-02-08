package com.inttra.mercury.configurationservice.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationDao;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class ConfigurationService implements ConfigurationReadOnlyService {

    private UIConfigurationDao uiConfigurationDao;

    @Inject
    public ConfigurationService(UIConfigurationDao uiConfigurationDao) {
        this.uiConfigurationDao = uiConfigurationDao;
    }

    @Override
    public Map<String, String> getNamedConfiguration(String configurationName) {
        if(Strings.isNullOrEmpty(configurationName)) {
            throw new IllegalArgumentException("Configuration name cannot be empty");
        }

        UIConfigurationEntry entry = uiConfigurationDao.selectSingleConfigurationNamedEntry(configurationName);
        if(entry == null) {
            return new HashMap<>();
        }
        return Map.of(entry.getName(), entry.getValue());
    }

    @Override
    public Map<String, String> getAllConfigurations() {
        return uiConfigurationDao.selectAll().stream()
                .collect(Collectors.toMap(UIConfigurationEntry::getName, UIConfigurationEntry::getValue));
    }

    public Map<String, String> getChatbotConfig() {
        return uiConfigurationDao.selectChatbotConfig().stream()
                .collect(Collectors.toMap(UIConfigurationEntry::getName, UIConfigurationEntry::getValue));
    }
}
