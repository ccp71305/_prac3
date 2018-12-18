package com.inttra.mercury.aw.uploads.application.status;

import com.google.common.util.concurrent.AbstractScheduledService;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.aw.uploads.infrastructure.reactor.Reactor;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.PriorityQueue;
import java.util.concurrent.TimeUnit;

@Slf4j
@Singleton
public class StatusCheckScheduler extends AbstractScheduledService {
    public static final int MAX_SCHEDULED = 1000;
    private final PriorityQueue<ScheduledUpdateStatusCommand> commandsQueue = new PriorityQueue<>();
    private final Reactor<UpdateStatusCommand> reactor;
    private final Clock clock;

    @Inject
    public StatusCheckScheduler(Reactor<UpdateStatusCommand> reactor, Clock clock) {
        this.reactor = reactor;
        this.clock = clock;
    }

    public synchronized void schedule(UpdateStatusCommand command, LocalDateTime... plannedAtDates) {
        for (LocalDateTime plannedAt : plannedAtDates) {
            schedule(command, plannedAt);
        }
    }

    private void schedule(UpdateStatusCommand command, LocalDateTime plannedAt) {
        if (commandsQueue.size() < MAX_SCHEDULED) {
            ScheduledUpdateStatusCommand scheduledUpdateStatusCommand = ScheduledUpdateStatusCommand.builder()
                    .updateStatusCommand(command)
                    .plannedAt(plannedAt)
                    .build();
            commandsQueue.add(scheduledUpdateStatusCommand);
            log.info("Scheduled status update at {} in queue size = {}", plannedAt, commandsQueue.size());
        } else {
            log.info("Reached maximum of scheduled status checks = {}.", commandsQueue.size());
        }
    }

    @Override
    protected void startUp() throws Exception {
        log.info("Starting upload status check scheduler service");
    }

    @Override
    protected void runOneIteration() throws Exception {
        LocalDateTime now = LocalDateTime.now(clock);
        ScheduledUpdateStatusCommand peek = commandsQueue.peek();
        while (peek != null && now.isAfter(peek.getPlannedAt())) {
            ScheduledUpdateStatusCommand statusCommand = commandsQueue.poll();
            if (statusCommand != null) {
                reactor.put(statusCommand.getUpdateStatusCommand());
            }
            peek = commandsQueue.peek();
        }
    }

    @Override
    protected Scheduler scheduler() {
        return Scheduler.newFixedRateSchedule(0, 1, TimeUnit.SECONDS);
    }
}
