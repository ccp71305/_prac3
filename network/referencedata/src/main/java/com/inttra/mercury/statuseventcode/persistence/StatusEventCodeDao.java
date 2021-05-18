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

    public List<StatusEventCode> getStatusEventCodes(String eventCodee, String classifier, String description){
        return statusEventCodeMapper.selectStatusEventCode(StatusEventCode.builder().eventCode(eventCodee).classifier(classifier).description(description).active(true).build());
    }
}
