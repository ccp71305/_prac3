package com.inttra.mercury.sefeed.service;

import com.google.inject.Inject;
import com.inttra.mercury.common.exception.EPersistence;
import com.inttra.mercury.common.vo.ContainerEvent;
import com.inttra.mercury.sefeed.dao.CSEDao;
import com.inttra.mercury.sefeed.dao.CSEFeedDao;
import com.inttra.mercury.sefeed.util.CContentVO;

import java.math.BigDecimal;
import java.util.List;

public class CSEFeedService {
    private CSEFeedDao seFeedDao;
    private CSEDao seDao;

    @Inject
    public CSEFeedService(CSEFeedDao seFeedDao, CSEDao seDao) {
        this.seFeedDao = seFeedDao;
        this.seDao = seDao;
    }

    public void save(ContainerEvent se) {
        seDao.save(se);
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