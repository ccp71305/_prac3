package com.inttra.mercury.booking.bridge.common.listener.support;

import com.inttra.mercury.booking.bridge.common.listener.Listener;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class ListenerManagerTest {

    private ListenerManager manager;
    private TestListener listener1;

    static class TestListener implements Listener {
        AtomicBoolean started = new AtomicBoolean(false);
        AtomicBoolean stopped = new AtomicBoolean(false);

        @Override
        public void startup() {
            started.set(true);
        }

        @Override
        public void shutdown() {
            stopped.set(true);
        }
    }

    @BeforeEach
    void setUp() {
        listener1 = new TestListener();
        manager = new ListenerManager(listener1);
    }

    @AfterEach
    void tearDown() throws Exception {
        manager.stop();
    }

    @Test
    void testStartAndStop() throws Exception {
        manager.start();
        // Give some time for threads to run
        // Wait up to 2 seconds for the listener to start
        int attempts = 0;
        while (!listener1.started.get() && attempts < 20) {
            Thread.sleep(100);
            attempts++;
        }
        assertTrue(listener1.started.get());

        manager.stop();
        assertTrue(listener1.stopped.get());
    }
}
