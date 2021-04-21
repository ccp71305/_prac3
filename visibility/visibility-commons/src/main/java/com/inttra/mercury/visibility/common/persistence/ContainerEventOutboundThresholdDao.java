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
        int rowsUpdated = mapper.incrementTransactionCount(integrationProfileFormatId, transactionsPerFile,timeLimitInMinutes);
        if (rowsUpdated == 0) {
            rowsUpdated = mapper.addOutboundThreshold(integrationProfileFormatId, transactionsPerFile,timeLimitInMinutes);
        }
        return (rowsUpdated == 1);
    }

    public List<OutboundThreshold> getOutboundThresholds() {
        return mapper.getOutboundThreshold();
    }

    public boolean unlockThreshold(Integer integrationProfileFormatId,
                                   Integer outboundTransactionCount,
                                   Long lastExecutionDatetime,
                                   Long lastTransactionCreationDatetime) {
        return (mapper.updateOutboundThreshold(integrationProfileFormatId, outboundTransactionCount, lastExecutionDatetime, lastTransactionCreationDatetime, 0) == 1);
    }

    public boolean unlockThreshold(Integer integrationProfileFormatId) {
        return  (mapper.updateLock(0, integrationProfileFormatId) == 1);
    }

    public boolean lockThreshold(Integer integrationProfileFormatId) {
        return  (mapper.updateLock(1, integrationProfileFormatId) == 1);
    }

}