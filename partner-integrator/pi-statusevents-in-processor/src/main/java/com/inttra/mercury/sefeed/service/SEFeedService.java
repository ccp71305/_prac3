package com.inttra.mercury.sefeed.service;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EPersistence;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.sefeed.dao.ContainerEventDao;
import com.inttra.mercury.sefeed.dao.StatusEventFeedDao;
import com.inttra.mercury.sefeed.util.CContentVO;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.util.List;

@Slf4j
public class SEFeedService {
    private StatusEventFeedDao seFeedDao;
    private ContainerEventDao seDao;

    @Inject
    public SEFeedService(StatusEventFeedDao seFeedDao, ContainerEventDao seDao) {
        this.seFeedDao = seFeedDao;
        this.seDao = seDao;
    }

    public void save(ContainerEvent containerEvent) {
        seDao.save(containerEvent);
        log.info("Save ContainerEvent with Id :" + containerEvent.getId());
    }

    /**
     * Method to bulk update SE Feed status using feed id
     */
    public void updateSEFeedStatus(final List<BigDecimal> seFeedIds, final int status) throws EPersistence {
        seFeedDao.updateSEFeedStatus(seFeedIds, status);
    }

    /**
     * Method to get a number of Status Event transaction header id and SE Feed
     * ID mentioned in fetch size for a batch of carriers
     */
    public List<String> getStatusEventByBatchNumbers(final List<Integer> batchNumbers, final Integer fetchSize) throws EPersistence {
        return seFeedDao.getStatusEventByBatchNumbers(batchNumbers, fetchSize);
    }

    public CContentVO getSEDetails(final String transactionId) throws EPersistence {
        return seFeedDao.getSEDetails(transactionId);
    }

    /**
     * Method to reset SE feed status back to SUBMITTED or COMPLETED if records
     * stay in PROCESSING status for long if timer gets stuck for some reason.
     */
    public void resetSEFeedStatus() throws EPersistence {
        seFeedDao.resetSEFeedStatus();
    }
}