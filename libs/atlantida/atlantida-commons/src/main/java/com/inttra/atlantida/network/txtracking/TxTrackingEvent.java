package com.inttra.atlantida.network.txtracking;

import java.time.LocalDateTime;

public interface TxTrackingEvent {
    String getEventId();
    LocalDateTime getStartTimestamp();
    LocalDateTime getEndTimestamp();
    String getStatus();
}
