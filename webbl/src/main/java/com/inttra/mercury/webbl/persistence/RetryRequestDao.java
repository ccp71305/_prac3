package com.inttra.mercury.webbl.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.webbl.model.RetryRequest;

import java.util.Date;
import java.util.List;

public class RetryRequestDao {

    @Inject
    RetryRequestMapper mapper;

    public List<RetryRequest> loadRetryRequests() {
        return mapper.getRetryRequests();
    }

    public Date getDBDate() {
        return mapper.getDBDate();
    }

    public void update(RetryRequest retryRequest) {
        mapper.updateRetryRequest(retryRequest);
    }

    public void insert(RetryRequest retryRequest) {
        mapper.insertRetryRequest(retryRequest);
    }

    public void delete(RetryRequest retryRequest) {
        mapper.deleteRetryRequest(retryRequest);
    }
}
