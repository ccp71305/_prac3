package com.inttra.mercury.common.listener.mq;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;

public class ListenerManagerTest {

    private ListenerManager manager;
    private TestListener listener1;
    private TestListener listener2;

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
        listener2 = new TestListener();
        manager = new ListenerManager(Arrays.asList(listener1, listener2));
    }

    @AfterEach
    void tearDown() throws Exception {
        manager.stop();
    }

    @Test
    void testStartAndStop() throws Exception {
        manager.start();
        // Give some time for threads to run
        Thread.sleep(100);
        assertTrue(listener1.started.get());
        assertTrue(listener2.started.get());

        manager.stop();
        assertTrue(listener1.stopped.get());
        assertTrue(listener2.stopped.get());
    }
}
