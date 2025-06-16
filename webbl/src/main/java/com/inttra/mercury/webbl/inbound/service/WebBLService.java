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
