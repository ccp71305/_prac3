package com.inttra.mercury.webbl.common.listener.support;


import com.inttra.mercury.webbl.common.listener.InttraDBListener;
import com.inttra.mercury.webbl.common.listener.Listener;
import com.inttra.mercury.webbl.common.listener.NetworkDBListener;
import com.inttra.mercury.webbl.config.RetryConfig;
import com.inttra.mercury.webbl.config.WebBLConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ListenerManagerTest {

    private Listener pdfListener;
    private Listener zipListener;
    private NetworkDBListener dbListener;
    private InttraDBListener inttraDBListener;
    private WebBLConfig config;
    private RetryConfig retryConfig;
    private ListenerManager manager;

    @BeforeEach
    void setUp() {
        pdfListener = mock(Listener.class);
        zipListener = mock(Listener.class);
        dbListener = mock(NetworkDBListener.class);
        inttraDBListener = mock(InttraDBListener.class);
        config = mock(WebBLConfig.class);
        retryConfig = mock(RetryConfig.class);

        when(config.getRetryConfig()).thenReturn(retryConfig);
        when(retryConfig.getRetryIntervalInMinutes()).thenReturn(5);

        manager = new ListenerManager(pdfListener, zipListener, dbListener, inttraDBListener, config);
    }

    @Test
    void start_shouldStartAllListeners() throws InterruptedException {
        manager.start();

        // Wait briefly to allow async tasks to execute
        TimeUnit.MILLISECONDS.sleep(100);

        verify(pdfListener, atLeastOnce()).startup();
        verify(zipListener, atLeastOnce()).startup();

    }

    @Test
    void stop_shouldShutdownAllListenersAndExecutors() throws InterruptedException {
        manager.start();
        manager.stop();

        verify(pdfListener).shutdown();
        verify(zipListener).shutdown();
        verify(dbListener).shutdown();
        verify(inttraDBListener).shutdown();
    }
}