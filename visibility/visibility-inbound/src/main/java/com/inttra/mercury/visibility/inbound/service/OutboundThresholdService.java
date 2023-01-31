package com.inttra.mercury.visibility.inbound.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.visibility.common.model.containerEvent.OutboundThreshold;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdDao;
import com.inttra.mercury.visibility.common.persistence.ContainerEventOutboundThresholdReadOnlyDao;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.List;

@Slf4j
@Singleton
public class OutboundThresholdService {
    private final ContainerEventOutboundThresholdReadOnlyDao containerEventOutboundThresholdReadOnlyDao;
    private final ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao;

    @Inject
    public OutboundThresholdService(ContainerEventOutboundThresholdReadOnlyDao containerEventOutboundThresholdReadOnlyDao,
                                    ContainerEventOutboundThresholdDao containerEventOutboundThresholdDao) {
        this.containerEventOutboundThresholdDao = containerEventOutboundThresholdDao;
        this.containerEventOutboundThresholdReadOnlyDao = containerEventOutboundThresholdReadOnlyDao;
    }

    /**
     * Get one or all OutboundThreshold rows
     * If integrationProfileFormatId is provided, get OutboundThreshold matching integrationProfileFormatId
     * If integrationProfileFormatId is not provided, get all rows from OutboundThreshold
     * @param integrationProfileFormatId - ID to be searched
     * @return List of 0, 1 or all OutboundThreshold rows.
     */
    public List<OutboundThreshold> getThresholds(Integer integrationProfileFormatId) {
        if (integrationProfileFormatId == null) {
            return containerEventOutboundThresholdReadOnlyDao.getOutboundThresholds();
        } else {
            OutboundThreshold outboundThreshold = containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(integrationProfileFormatId);
            return (outboundThreshold == null)
                ? Collections.emptyList()
                : List.of(outboundThreshold);
        }
    }

    /**
     * Update OutboundThreshold table with the provided details
     * @param outboundThreshold - Record to be updated. Only non-null values will be updated.
     * @return Updated OutboundThreshold row.
     */
    public OutboundThreshold updateOutboundThreshold(OutboundThreshold outboundThreshold) {
        if (containerEventOutboundThresholdDao.updateOutboundThreshold(outboundThreshold)) {
            // give some time for the read-only instance to update
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
            return containerEventOutboundThresholdReadOnlyDao.getOutboundThreshold(outboundThreshold.getIntegrationProfileFormatId());
        } else {
            return null;
        }
    }
}
