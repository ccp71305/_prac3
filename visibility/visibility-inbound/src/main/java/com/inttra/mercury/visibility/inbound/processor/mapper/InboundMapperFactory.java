package com.inttra.mercury.visibility.inbound.processor.mapper;

import com.inttra.mercury.visibility.inbound.processor.model.DataSourceType;
import lombok.extern.slf4j.Slf4j;

import jakarta.inject.Inject;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Returns appropriate Container Event Inbound Mapper
 */
@Slf4j
public class InboundMapperFactory {
    private final Map<DataSourceType, InboundToSubmissionMapper> activeMappers;

    @Inject
    public InboundMapperFactory(Set<InboundToSubmissionMapper> mappers) {
        activeMappers = mappers
                .stream()
                .collect(Collectors.toConcurrentMap(InboundToSubmissionMapper::getSourceType, mapper -> mapper));
    }

    public InboundToSubmissionMapper getMapper(DataSourceType ediDataSourceType) throws IllegalArgumentException {
        if (ediDataSourceType == null) {
            throw new IllegalArgumentException("EDI Data Source Type is required");
        }
        return activeMappers.get(ediDataSourceType);
    }
}
