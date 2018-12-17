package com.inttra.mercury.aw.uploads.application.status;

import com.inttra.mercury.aw.uploads.infrastructure.reactor.Reactor;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.concurrent.TimeUnit;

import static org.awaitility.Awaitility.await;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.reset;

public class StatusCheckSchedulerTest {
    private final Reactor<UpdateStatusCommand> reactorMock = mock(Reactor.class);
    private final Clock systemUTC = Clock.systemUTC();
    private StatusCheckScheduler scheduler;

    @Before
    public void setUp() {
        scheduler = new StatusCheckScheduler(reactorMock, systemUTC);
        scheduler.startAsync().awaitRunning();
    }

    @After
    public void tearDown() {
        reset(reactorMock);
        scheduler.stopAsync().awaitTerminated();
    }

    @Test
    public void shouldScheduleStatusCheckInOrder() {
        scheduler.schedule(createCommand("last"), LocalDateTime.now(systemUTC).plusSeconds(3));
        scheduler.schedule(createCommand("middle"), LocalDateTime.now(systemUTC).plusSeconds(2));
        scheduler.schedule(createCommand("first"), LocalDateTime.now(systemUTC).plusSeconds(1));

        await().atMost(5, TimeUnit.SECONDS).untilAsserted(() -> {
            InOrder inOrderVerifier = inOrder(reactorMock);
            inOrderVerifier.verify(reactorMock).put(eq(createCommand("first")));
            inOrderVerifier.verify(reactorMock).put(eq(createCommand("middle")));
            inOrderVerifier.verify(reactorMock).put(eq(createCommand("last")));
        });
    }

    @Test
    public void shouldExecuteTimely() {
        scheduler.schedule(createCommand("first"), LocalDateTime.now(systemUTC).plusSeconds(2));

        await().atLeast(2, TimeUnit.SECONDS)
                .atMost(4, TimeUnit.SECONDS)
                .untilAsserted(() -> {
                    Mockito.verify(reactorMock).put(eq(createCommand("first")));
                });
    }

    private UpdateStatusCommand createCommand(String uploadTrackingId) {
        return UpdateStatusCommand.builder()
                .tenantContext(null)
                .uploadTrackingId(uploadTrackingId)
                .build();
    }
}