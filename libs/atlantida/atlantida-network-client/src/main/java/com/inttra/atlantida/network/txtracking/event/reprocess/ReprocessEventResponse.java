package com.inttra.atlantida.network.txtracking.event.reprocess;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.atlantida.network.txtracking.TxTrackingReprocessEvent;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
class ReprocessEventResponse implements TxTrackingReprocessEvent {
    private List<String> messages;
}
