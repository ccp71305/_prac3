package com.inttra.mercury.aw.uploads.application.status;

import lombok.Builder;
import lombok.Value;

import java.time.LocalDateTime;

@Value
@Builder
public final class ScheduledUpdateStatusCommand implements Comparable<ScheduledUpdateStatusCommand> {
    private final UpdateStatusCommand updateStatusCommand;
    private final LocalDateTime plannedAt;

    @Override
    public int compareTo(ScheduledUpdateStatusCommand command) {
        return this.plannedAt.compareTo(command.plannedAt);
    }
}
