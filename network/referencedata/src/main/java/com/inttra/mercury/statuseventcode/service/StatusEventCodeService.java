package com.inttra.mercury.statuseventcode.service;

import com.google.inject.Inject;
import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import com.inttra.mercury.statuseventcode.persistence.StatusEventCodeDao;

import java.util.List;

public class StatusEventCodeService {
    private final StatusEventCodeDao statusEventCodeDao;

    @Inject
    public StatusEventCodeService(StatusEventCodeDao statusEventCodeDao) {
        this.statusEventCodeDao = statusEventCodeDao;
    }

    public List<StatusEventCode> getStatusEventCodes(String eventCode, String classifier, String description){
        return statusEventCodeDao.getStatusEventCodes(eventCode, classifier, description);
    }

    public List<StatusEventCode> getAllStatusEventCodes(){
        return statusEventCodeDao.getStatusEventCodes(null, null, null);
    }
}
