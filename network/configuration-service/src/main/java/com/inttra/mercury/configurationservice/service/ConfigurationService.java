package com.inttra.mercury.configurationservice.service;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.configurationservice.config.UIServiceConfig;
import com.inttra.mercury.configurationservice.model.RumConfig;
import com.inttra.mercury.configurationservice.model.UIConfigurationEntry;
import com.inttra.mercury.configurationservice.persistence.aurora.UIConfigurationDao;
import jakarta.ws.rs.NotFoundException;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
public class ConfigurationService implements ConfigurationReadOnlyService {

    private UIConfigurationDao uiConfigurationDao;
    private UIServiceConfig uiServiceConfig;
    @Inject
    public ConfigurationService(UIConfigurationDao uiConfigurationDao, UIServiceConfig uiServiceConfig) {
        this.uiConfigurationDao = uiConfigurationDao;
        this.uiServiceConfig = uiServiceConfig;
    }

    @Override
    public Map<String, String> getNamedConfiguration(String configurationName) {
        if (Strings.isNullOrEmpty(configurationName)) {
            throw new IllegalArgumentException("Configuration name cannot be empty");
        }

        UIConfigurationEntry entry = uiConfigurationDao.selectSingleConfigurationNamedEntry(configurationName);
        if (entry == null) {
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


    public RumConfig getRumConfig() {
        RumConfig rumConfig = new RumConfig();
        UIConfigurationEntry uiConfigurationEntry = uiConfigurationDao.selectSingleConfigurationNamedEntry("rumEnabled");
        if (uiConfigurationEntry != null && uiConfigurationEntry.getValue().equalsIgnoreCase("true")) {
            rumConfig.setEnabled(true);
            rumConfig.setSecretKey(uiServiceConfig.getRumSecretKey());
        }
        return rumConfig;
    }

    /**
     * Updates an existing UI configuration entry in the database.
     * only existing configuration entries can be updated. This prevents
     * accidental creation of new configurations through the update endpoint.
     * @param configEntry the configuration entry containing the name and new value to update
     * @throws NotFoundException if the configuration name does not exist in the database (HTTP 404)
     */
    public void updateConfiguration(UIConfigurationEntry configEntry) {
        log.info("Updating UI configuration: name={}, value={}", configEntry.getName(), configEntry.getValue());

        // Validate that the configuration name exists in the database
        // This prevents attempting to update non-existent configurations
        UIConfigurationEntry existingEntry = uiConfigurationDao.selectSingleConfigurationNamedEntry(configEntry.getName());
        if (existingEntry == null) {
            throw new NotFoundException("Configuration with name '" + configEntry.getName() + "' does not exist");
        }

        // Perform the update operation
        uiConfigurationDao.updateUIConfigurationEntry(configEntry);
    }
}
