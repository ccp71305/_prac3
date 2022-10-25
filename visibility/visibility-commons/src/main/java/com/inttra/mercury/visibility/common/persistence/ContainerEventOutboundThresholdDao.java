package com.inttra.mercury.visibility.common.persistence;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.mapper.ContainerEventOutboundThresholdMapper;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
@Singleton
public class ContainerEventOutboundThresholdDao {
    private final static int RETRY = 3;
    private final ContainerEventOutboundThresholdMapper mapper;

    @Inject
    public ContainerEventOutboundThresholdDao(ContainerEventOutboundThresholdMapper mapper) {
        this.mapper = mapper;
    }

    public boolean incrementTransactionCount(Integer integrationProfileFormatId, Integer transactionsPerFile, Integer timeLimitInMinutes) {
        int rowsUpdated = mapper.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes);
        if (rowsUpdated == 0) {
            rowsUpdated = mapper.addOutboundThreshold(integrationProfileFormatId, transactionsPerFile, timeLimitInMinutes);
        }
        return (rowsUpdated == 1);
    }

    public List<OutboundThreshold> getOutboundThresholds() {
        return mapper.getOutboundThresholds();
    }

    public OutboundThreshold getOutboundThreshold(Integer integrationProfileFormatId) {
        return mapper.getOutboundThreshold(integrationProfileFormatId);
    }

    public boolean unlockThreshold(Integer integrationProfileFormatId,
                                   Integer processedTransactionCount,
                                   Long lastExecutionDatetime,
                                   Long lastTransactionCreationDatetime) {
        return (mapper.updateOutboundThreshold(integrationProfileFormatId, processedTransactionCount, lastExecutionDatetime, lastTransactionCreationDatetime, 0) == 1);
    }

    public boolean forcedUnlockThreshold(Integer integrationProfileFormatId,
                                         Long lastExecutionDatetime,
                                         Long newExecutionDatetime) {
        return  (mapper.forcedUnlock(integrationProfileFormatId, lastExecutionDatetime, newExecutionDatetime) == 1);
    }

    public boolean lockThreshold(Integer integrationProfileFormatId, Long newExecutionDatetime) {
        return  (mapper.lock(integrationProfileFormatId, newExecutionDatetime) == 1);
    }

}