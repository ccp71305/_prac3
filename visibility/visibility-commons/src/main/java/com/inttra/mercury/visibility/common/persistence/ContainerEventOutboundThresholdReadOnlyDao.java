package com.inttra.mercury.visibility.common.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdReadOnlyMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class ContainerEventOutboundThresholdReadOnlyDao {
    private final static int RETRY = 3;
    private final ContainerEventOutboundThresholdReadOnlyMapper mapper;

    @Inject
    public ContainerEventOutboundThresholdReadOnlyDao(ContainerEventOutboundThresholdReadOnlyMapper mapper) {
        this.mapper = mapper;
    }

    public List<OutboundThreshold> getOutboundThresholds() {
        return mapper.getOutboundThresholds();
    }
    public OutboundThreshold getOutboundThreshold(Integer integrationProfileFormatId) {
        return mapper.getOutboundThreshold(integrationProfileFormatId);
    }

}