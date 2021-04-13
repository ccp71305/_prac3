package com.inttra.mercury.visibility.common.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdMapper;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Singleton
public class ContainerEventOutboundThresholdDao {
    private final ContainerEventOutboundThresholdMapper mapper;

    @Inject
    public ContainerEventOutboundThresholdDao(ContainerEventOutboundThresholdMapper mapper) {
        this.mapper = mapper;
    }

    public Integer incrementTransactionCount(Integer integrationProfileFormatId) {
        return mapper.incrementOutboundThreshold(integrationProfileFormatId);
    }

}
