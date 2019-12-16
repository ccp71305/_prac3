package com.inttra.mercury.rates.contract.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.common.JsonUtil;
import com.inttra.mercury.rates.contract.model.TMContainer;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.inttra.mercury.rates.common.SharedUtil.getResourceAsString;

/**
 * This class will load map from a resource file
 * The map will have an ISO Container Code as the Key and TMContainer as Value
 */
@Slf4j
@Singleton
public class ISOContainerToTmContainer {
    private static final String ISO_CONTAINER_MAP_RESOURCE_FILE = "contract-rates/ISOContainerToTMContainerMap.json";
    private final Map<String, TMContainer> containerMap;

    @Inject
    public ISOContainerToTmContainer() {
        containerMap = JsonUtil.fromJsonArrayString(getResourceAsString(this.getClass().getClassLoader(), ISO_CONTAINER_MAP_RESOURCE_FILE), new TypeReference<ConcurrentHashMap<String, TMContainer>>() {});
    }

    public TMContainer getTMContainerFromIsoContainerCode(String isoContainerCode) {
        return containerMap.getOrDefault(isoContainerCode, null);
    }

}
