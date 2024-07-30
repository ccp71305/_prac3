package com.inttra.mercury.webbl.inbound.service;

import com.google.inject.Inject;
import com.inttra.mercury.webbl.model.RetryRequest;
import com.inttra.mercury.webbl.persistence.RetryRequestDao;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.List;

@Slf4j
public class RetryRequestService {

    RetryRequestDao requestDao;

    @Inject
    public RetryRequestService(RetryRequestDao requestDao) {
        this.requestDao = requestDao;
    }

    public Date getDBDate() {
        return requestDao.getDBDate();
    }

    public void insert(RetryRequest retryRequest) {
        requestDao.insert(retryRequest);
    }

    public void update(RetryRequest retryRequest) {
        requestDao.update(retryRequest);
    }

    public void delete(RetryRequest retryRequest) {
        requestDao.delete(retryRequest);
    }

    public List<RetryRequest> loadRetryRequests() {
        return requestDao.loadRetryRequests();
    }
}
