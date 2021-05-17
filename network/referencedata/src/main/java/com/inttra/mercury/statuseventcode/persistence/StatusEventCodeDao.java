package com.inttra.mercury.statuseventcode.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import com.inttra.mercury.statuseventcode.persistence.mapper.aurora.StatusEventCodeMapper;

import java.util.List;

public class StatusEventCodeDao {
    private final StatusEventCodeMapper statusEventCodeMapper;

    @Inject
    public StatusEventCodeDao(StatusEventCodeMapper statusEventCodeMapper) {
        this.statusEventCodeMapper = statusEventCodeMapper;
    }

    public List<StatusEventCode> getAllCodes(){
        return statusEventCodeMapper.selectAll();
    }

    public List<StatusEventCode> getStatusEventCodeByEventCode(String eventCodee){
        return statusEventCodeMapper.selectByEventCode(eventCodee);
    }
}
