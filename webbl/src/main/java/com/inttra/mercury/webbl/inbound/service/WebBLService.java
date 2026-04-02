package com.inttra.mercury.webbl.inbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.webbl.model.WebBLProcessRequest;
import com.inttra.mercury.webbl.model.schema.BlCrossReferenceType;
import com.inttra.mercury.webbl.persistence.WebBLDao;

import java.util.List;

public class WebBLService {

    @Inject
    WebBLDao webBLDao;

    public List<WebBLProcessRequest> loadWebBLProcessRequestList() {
        return webBLDao.loadRetryRequests();
    }

    /**
     * Atomically claims and loads the oldest 5000 SUBMITTED WebBL process requests.
     * Safe for concurrent application instances — Oracle row-level locking ensures
     * each instance claims a distinct batch.
     *
     * @return the list of claimed process requests, or empty list if none available
     */
    public List<WebBLProcessRequest> claimAndLoadWebBLProcessRequests() {
        return webBLDao.claimAndLoadRequests();
    }

    public void updateWebBLProcessRequests(List<WebBLProcessRequest> processRequests, String status) {
        webBLDao.updateWebBLProcessRequests(processRequests, status);
    }

    public Integer purgeWebBLProcessRequests() {
        return webBLDao.purgeWebBLProcessRequests();
    }

    public BlCrossReferenceType getBlCrossReferenceType(Integer blNumber) {
        return webBLDao.getBlCrossReferenceType(blNumber);
    }
}
