package com.inttra.atlantida.network.txtracking;

import java.time.LocalDateTime;

public interface TxTrackingComponent {
    String getName();
    String getRunId();
    LocalDateTime getStartTimestamp();
    LocalDateTime getEndTimestamp();
    String getExitStatus();
    String getStartRunEventId();
    String getEndRunEventId();
}
