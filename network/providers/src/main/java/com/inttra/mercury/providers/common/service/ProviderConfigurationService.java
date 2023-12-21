package com.inttra.mercury.providers.common.service;

import com.google.inject.Inject;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderConfiguration;
import com.inttra.mercury.providers.common.model.ProviderConfigurationAttributeType;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.persistance.ProviderConfigurationDao;
import lombok.extern.slf4j.Slf4j;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
public class ProviderConfigurationService {

    private ProviderConfigurationDao providerConfigurationDao;
    private NetworkParticipantReadService networkParticipantService;

    @Inject
    public ProviderConfigurationService(ProviderConfigurationDao providerConfigurationDao, NetworkParticipantReadService networkParticipantService) {
        this.providerConfigurationDao = providerConfigurationDao;
        this.networkParticipantService = networkParticipantService;
    }

    public List<Map<String, Object>> getProviderConfigurations(ProviderType providerType) {
        return getGroupedProviderConfigurations(providerType).entrySet().stream()
                .map(entry -> buildProviderConfigurations(entry.getValue()))
                .collect(Collectors.toList());
    }

    public Map<Integer, List<ProviderConfiguration>> getGroupedProviderConfigurations(ProviderType providerType) {
        return providerConfigurationDao.getProviderConfigurations(providerType)
                .stream()
                .filter(Objects::nonNull)
                .collect(Collectors.groupingBy(ProviderConfiguration::getNetworkParticipantId));
    }

    public Map<String, Object> getProviderConfigurationByProviderId(ProviderType providerType, int providerNetworkParticipantId) {
        List<ProviderConfiguration> providerConfigurationsFromDB = providerConfigurationDao.getProviderConfigurationsByProviderId(providerType, providerNetworkParticipantId);
        return buildProviderConfigurations(providerConfigurationsFromDB);
    }

    /**
     * Build Provider Configurations from DB
     * 1. Group configuration by Attribute Type
     * 2. Group configuration by Attribute Name
     * based on the attribute name and value type, but the Config results map.
     * @param providerConfigurationsFromDB
     * @return
     */
    private Map<String, Object> buildProviderConfigurations(List<ProviderConfiguration> providerConfigurationsFromDB) {

        Map<String, Object> configResults = new HashMap<>();

        //Step 1: Group the results by AttributeType - TEXT, BOOLEAN, NETWORK_PARTICIPANT
        Map<ProviderConfigurationAttributeType, List<ProviderConfiguration>> providerConfigurationGroupedByType =
                providerConfigurationsFromDB.stream().collect(Collectors.groupingBy(prdConfig -> prdConfig.getAttributeType()));

        // For each grouped(by Type) entry
        providerConfigurationGroupedByType.entrySet().forEach(entry -> {
            // Further group entries by Name
            Map<String, List<ProviderConfiguration>> configurationValuesGroupedByName = entry.getValue().stream()
                    .collect(Collectors.groupingBy(prdCfg -> prdCfg.getAttributeName()));

            // For each grouped(by Name) entry
            configurationValuesGroupedByName.entrySet().forEach(entryByName -> {

                switch (entry.getKey()) {
                    case TEXT:
                        buildConfigurationsForText(entryByName.getValue(), configResults);
                        break;

                    case NETWORK_PARTICIPANT:
                        buildConfigurationForNetworkParticipant(entryByName.getValue(), configResults);
                        break;

                    case BOOLEAN:
                        buildConfigurationForBoolean(entryByName.getValue(), configResults);
                        break;

                    default:
                        throw new IllegalArgumentException("Invalid Attribute type");
                }
            });
        });

        return configResults;
    }

    private void buildConfigurationsForText(List<ProviderConfiguration> providerConfigurationList, Map<String, Object> configResults) {
        if(providerConfigurationList != null && !providerConfigurationList.isEmpty()) {
            // Add single value
            providerConfigurationList.stream()
                    .filter(config -> !config.isMultiValued())
                    .forEach(config -> configResults.put(config.getAttributeName(), config.getAttributeValue()));

            if(providerConfigurationList.stream().anyMatch(ProviderConfiguration::isMultiValued)) {
                configResults.put(providerConfigurationList.get(0).getAttributeName(), providerConfigurationList.stream()
                        .map(ProviderConfiguration::getAttributeValue).collect(Collectors.toList()));
            }
        }
    }

    private void buildConfigurationForBoolean(List<ProviderConfiguration> providerConfigurationList, Map<String, Object> configResults) {
        // Boolean configurations can not be in list. its always single valued.
        if(providerConfigurationList != null && !providerConfigurationList.isEmpty()) {
            providerConfigurationList.stream()
                    .forEach(config -> configResults.put(config.getAttributeName(), Boolean.valueOf(config.getAttributeValue())));
        }
    }


    private void buildConfigurationForNetworkParticipant(List<ProviderConfiguration> providerConfigurationList, Map<String, Object> configResults) {
        if(providerConfigurationList != null && !providerConfigurationList.isEmpty()) {
            // Add single value
            providerConfigurationList.stream()
                    .filter(config -> !config.isMultiValued())
                    .forEach(config -> configResults.put(config.getAttributeName(), getNetworkParticipant(config.getAttributeValue())));

            if(providerConfigurationList.stream().anyMatch(ProviderConfiguration::isMultiValued)) {
                configResults.put(providerConfigurationList.get(0).getAttributeName(), providerConfigurationList.stream()
                        .map(attribute -> getNetworkParticipant(attribute.getAttributeValue()))
                        .sorted(Comparator.comparing(NetworkParticipant::getName)) // Sort by the company Name
                        .collect(Collectors.toList()));
            }
        }
    }

    /**
     * Get NetworkParticipant for given attribute value
     * Attribute value is NetworkParticipantId
     * @param attributeValue
     * @return
     */
    private NetworkParticipant getNetworkParticipant(String attributeValue) {
        return networkParticipantService.getNetworkParticipantById(Integer.valueOf(attributeValue)).orElseThrow(() ->
                new IllegalArgumentException("Invalid Np Id: provided"));
    }
}
