package com.inttra.mercury.visibility.processor.inbound.mapper;

import com.inttra.mercury.visibility.processor.inbound.model.DataSourceType;
import com.inttra.mercury.visibility.processor.inbound.model.EdiContainerEvent;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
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
                .collect(Collectors.toMap(InboundToSubmissionMapper::getSourceType, mapper -> mapper));
    }

    public InboundToSubmissionMapper getMapper(EdiContainerEvent ediContainerEvent) throws IllegalArgumentException {
        if (ediContainerEvent == null || ediContainerEvent.getDataSourceType() == null) {
            throw new IllegalArgumentException("Missing data source type");
        }
        return activeMappers.get(ediContainerEvent.getDataSourceType());
    }
}
