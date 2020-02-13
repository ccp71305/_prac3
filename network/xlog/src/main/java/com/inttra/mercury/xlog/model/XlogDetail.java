package com.inttra.mercury.xlog.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class XlogDetail {

    @NonNull
    private Xlog xlog;
    private XlogStatus xlogStatus = XlogStatus.Processing; // Default value
    private XlogEventStatus xlogEventHighestStatus = XlogEventStatus.Success; // default value.

    private List<XlogEntity> xlogEntityList;
    private List<XlogAttribute> xlogAttributeList;
    private List<XlogEvent> xlogEventList;
    private XlogTransaction xlogTransaction;
    private XlogRevision xlogRevision;
}
