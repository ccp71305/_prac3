package com.inttra.mercury.xlog.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
@Slf4j
public class XlogDetail {

    @NonNull
    private Xlog xlog;
    private XlogStatus xlogStatus = XlogStatus.Processing; // Default value
    private List<XlogEntity> xlogEntityList;
    private List<XlogAttribute> xlogAttributeList;
    private List<XlogEvent> xlogEventList;
    private XlogTransaction xlogTransaction;
    private XlogRevision xlogRevision;

    @JsonIgnore
    private XlogEvent currentEvent;

    @JsonIgnore
    public void startEvent(int eventTypeId){
        if (currentEvent != null) {
            throw new IllegalStateException("XlogEvent already started.");
        }
        currentEvent = XlogEvent.builder()
                .eventTypeId(eventTypeId)
                .eventStatusId(XlogEventStatus.Success.getCode())
                .startDate(new Date())
                .build();
    }

    @JsonIgnore
    public void endEvent() {
        if (currentEvent == null) {
            throw new IllegalStateException("XlogEvent not yet started.");
        }

        currentEvent.setEndDate(new Date());
        currentEvent.setLogDate(new Date());
        xlogEventList.add(currentEvent);
    }

    @JsonIgnore
    public void addEventDetail(XlogEventDetail xlogEventDetail) {
        if (currentEvent == null) {
            throw new IllegalStateException("XlogEvent not yet started.");
        }
        currentEvent.addXlogEventDetail(xlogEventDetail);
    }

    @JsonIgnore
    public void addEventArchive(XlogEventArchive xlogEventArchive) {
        if (currentEvent == null) {
            throw new IllegalStateException("XlogEvent not yet started.");
        }
        currentEvent.addXlogEventArchive(xlogEventArchive);
    }

    @JsonIgnore
    public void addEventAttribute(XlogEventAttribute xlogEventAttribute) {
        if (currentEvent == null) {
            throw new IllegalStateException("XlogEvent not yet started.");
        }
        currentEvent.addXlogEventAttribute(xlogEventAttribute);
    }

}
