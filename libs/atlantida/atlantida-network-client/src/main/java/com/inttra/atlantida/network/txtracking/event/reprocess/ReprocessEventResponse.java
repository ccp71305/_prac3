package com.inttra.atlantida.network.txtracking.event.reprocess;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.inttra.atlantida.network.txtracking.TxTrackingReprocessEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
class ReprocessEventResponse implements TxTrackingReprocessEvent {
    private List<String> messages;
}
