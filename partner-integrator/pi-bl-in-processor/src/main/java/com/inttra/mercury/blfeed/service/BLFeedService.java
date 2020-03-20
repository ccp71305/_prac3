package com.inttra.mercury.blfeed.service;

import com.google.inject.Inject;
import com.inttra.mercury.blfeed.dao.BLDao;
import com.inttra.mercury.blfeed.dao.BLDynamoDao;
import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.blfeed.model.BLVersion;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class BLFeedService {

    private BLDao blDao;
    private BLDynamoDao blDynamoDao;

    @Inject
    public BLFeedService(BLDao blDao, BLDynamoDao blDynamoDao) {
        this.blDao = blDao;
        this.blDynamoDao = blDynamoDao;
    }

    public BLContract getBLDetails(String siId) {
        return blDao.loadBL(siId);
    }

    public List<BLVersion> findByInttraReferenceNumber(String inttraRef) {
        return blDynamoDao.findByInttraReferenceNumber(inttraRef);
    }
}

