package com.inttra.mercury.statuseventcode.persistence;

import com.google.inject.Inject;
import com.inttra.mercury.statuseventcode.model.StatusEventCode;
import com.inttra.mercury.statuseventcode.persistence.mapper.aurora.StatusEventCodeMapper;

import java.util.List;

public class StatusEventCodeDao {
    @Inject
    private StatusEventCodeMapper statusEventCodeMapper;

    public List<StatusEventCode> getStatusEventCodes(String eventCode, String classifier, String description){
        return statusEventCodeMapper.selectStatusEventCode(StatusEventCode.builder()
                .eventCode(eventCode)
                .classifier(classifier)
                .description(description)
                .active(true)
                .build());
    }
}
