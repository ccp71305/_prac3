package com.inttra.mercury.rates.contract.service;

import com.fasterxml.jackson.databind.MappingIterator;
import com.fasterxml.jackson.databind.ObjectReader;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvParser;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.rates.contract.model.tm.TMContainer;
import com.inttra.mercury.rates.networkservices.containertype.ContainerTypeClient;
import com.inttra.mercury.rates.networkservices.containertype.model.ContainerType;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Arrays;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import static com.inttra.mercury.rates.common.SharedUtil.getResourceAsString;

/**
 * This class will load map from a resource file
 * The map will have an ISO Container Code as the Key and TMContainer as Value
 */
@Slf4j
@Singleton
public class ISOContainerToTmContainer {
    private static final String ISO_CONTAINER_MAP_RESOURCE_FILE = "contract-rates/ISOContainerToTMContainerMap.csv";
    private final Map<String, TMContainer> containerMap;
    private final Set<ContainerType> isoContainerTypes;

    @Inject
    public ISOContainerToTmContainer(ContainerTypeClient containerTypeClient) {
        containerMap = csvToMap();
        isoContainerTypes = getIsoContainerCodesFromMap(containerTypeClient);
    }

    public TMContainer getTMContainerFromIsoContainerCode(String isoContainerCode) {
        return containerMap.getOrDefault(isoContainerCode, null);
    }

    private Set<ContainerType> getIsoContainerCodesFromMap(ContainerTypeClient containerTypeClient) {
        return containerMap.keySet()
                .parallelStream()
                .map(isoCode -> containerTypeClient.getContainerGroupType(isoCode).orElse(null))
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
    }

    public Set<ContainerType> getIsoContainerCodes() {
        return isoContainerTypes;
    }

    private Map<String, TMContainer> csvToMap() {
        String csvContent = getResourceAsString(this.getClass().getClassLoader(), ISO_CONTAINER_MAP_RESOURCE_FILE);
        if (Strings.isNullOrEmpty(csvContent)) {
            throw new IllegalArgumentException("Empty CSV content not allowed");
        }
        try {
            Map<String, TMContainer> containerMap = new ConcurrentHashMap<>();
            CsvMapper csvMapper = new CsvMapper();
            csvMapper.enable(CsvParser.Feature.WRAP_AS_ARRAY);
            ObjectReader oReader = csvMapper.readerFor(String[].class);
            MappingIterator<String[]> iterator = oReader.readValues(csvContent);
            while (iterator.hasNext()) {
                String[] values = iterator.next();
                if (values.length == 3 &&
                        !Strings.isNullOrEmpty(values[0]) &&
                        !Strings.isNullOrEmpty(values[1]) &&
                        !Strings.isNullOrEmpty(values[2])) {
                    containerMap.put(values[0], new TMContainer(values[1], values[2]));
                } else {
                    log.warn(String.format("Invalid data %s", Arrays.asList(values)));
                }
            }
            return containerMap;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

}
