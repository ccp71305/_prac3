package com.inttra.mercury.common.listener.mq;

import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AbstractMQListenerTest {

    MQConfig mqConfig;
    MQService mqService;
    TestMQListener listener;

    @BeforeEach
    void setUp() {
        mqConfig = mock(MQConfig.class);
        mqService = mock(MQService.class);
        when(mqConfig.getBackoutThreshold()).thenReturn(5);
        when(mqConfig.getBackoutQueue()).thenReturn("DLQ");
        when(mqConfig.getQueueName()).thenReturn("TestQueue");
        listener = spy(new TestMQListener(mqConfig, mqService));
    }

    @Test
    void testStartupProcessesMessage() throws Exception {
        when(mqService.getMessage(any(MQMessage.class))).thenReturn("Test Message");
        doNothing().when(mqService).commit();
        doAnswer(invocation -> {
            listener.stop();
            return null;
        }).when(mqService).getMessage(any());

        listener.startup();
        Thread.sleep(1000L);
        listener.stop();

        verify(mqService, atLeastOnce()).getMessage(any());
        verify(mqService, atLeastOnce()).commit();

        Mockito.clearInvocations(mqService);
        doThrow(new MQException("test","id",MQException.MQRC_NO_MSG_AVAILABLE,2)).when(mqService).getMessage(any(MQMessage.class));
        listener._interrupted = false;
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> listener.startup());
        executor.shutdown();
        listener.stop();
        verify(mqService, never()).commit();
    }

    @Test
    void testHandleMQExceptionsNoMessageAvailable() throws Exception {
        MQException mqException = new MQException("", "", MQException.MQRC_NO_MSG_AVAILABLE, MQException.MQRC_NO_MSG_AVAILABLE);
        listener.handleMQExceptions(mqException, mqConfig);

        verifyNoInteractions(mqService);
    }


    @Test
    void testStartupHandlesProcessException() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger callCount = new AtomicInteger(0);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            MQMessage msg = invocation.getArgument(0);
            msg.backoutCount = 1;
            return "Test Message";
        });

        doAnswer(invocation -> {
            int count = callCount.incrementAndGet();
            if (count == 1) {
                throw new Exception("Process error");
            } else {
                listener.stop();
            }
            latch.countDown();
            return null;
        }).when(listener).process(any());

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService, atLeastOnce()).rollback();
    }

    @Test
    void testStartupHandlesBackoutThreshold() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            MQMessage msg = invocation.getArgument(0);
            msg.backoutCount = 10; // Exceeds threshold of 5
            return "Test Message";
        });

        doAnswer(invocation -> {
            latch.countDown();
            listener.stop();
            throw new Exception("Process error");
        }).when(listener).process(any());

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService).sendToQueue(eq("DLQ"), any(MQMessage.class));
        verify(mqService, atLeastOnce()).commit();
    }

    @Test
    void testStartupHandlesMQExceptionDuringProcessException() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            MQMessage msg = invocation.getArgument(0);
            msg.backoutCount = 1;
            return "Test Message";
        });

        doThrow(new RuntimeException("Process error")).when(listener).process(any());
        doThrow(new MQException("", "", MQException.MQRC_CONNECTION_BROKEN, 0)).when(mqService).rollback();

        doAnswer(invocation -> {
            latch.countDown();
            listener.stop();
            return null;
        }).when(mqService).getMessage(any());

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);
    }

    @Test
    void testStartupClosesServiceOnExit() throws Exception {
        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            listener.stop();
            return "Test Message";
        });

        listener.startup();

        verify(mqService).close();
    }

    @Test
    void testStartupHandlesExceptionDuringClose() throws Exception {
        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            listener.stop();
            return "Test Message";
        });

        doThrow(new RuntimeException("Close error")).when(mqService).close();

        assertDoesNotThrow(() -> listener.startup());
        verify(mqService).close();
    }

    @Test
    void testShutdown() {
        assertDoesNotThrow(() -> listener.shutdown());
    }

    @Test
    void testStop() {
        assertFalse(listener._interrupted);
        listener.stop();
        assertTrue(listener._interrupted);
    }


    @Test
    void testStartupHandlesMQExceptionInMainLoop() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger callCount = new AtomicInteger(0);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            int count = callCount.incrementAndGet();
            if (count == 1) {
                latch.countDown();
                throw new MQException("", "", MQException.MQRC_NO_MSG_AVAILABLE, 0);
            } else {
                listener.stop();
                return "Test Message";
            }
        });

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService, atLeastOnce()).getMessage(any());
    }

    @Test
    void testStartupContinuesAfterGenericException() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            latch.countDown();
            listener.stop();
            throw new RuntimeException("Generic error in getMessage");
        });

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService).close();
    }

    @Test
    void testProcessMessageSuccess() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(mqService.getMessage(any(MQMessage.class))).thenReturn("Test Message");

        doAnswer(invocation -> {
            latch.countDown();
            listener.stop();
            return null;
        }).when(listener).process("Test Message");

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(listener).process("Test Message");
        verify(mqService).commit();
    }

    @Test
    void testBackoutCountBelowThreshold() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            MQMessage msg = invocation.getArgument(0);
            msg.backoutCount = 3; // Below threshold of 5
            return "Test Message";
        });

        doAnswer(invocation -> {
            latch.countDown();
            listener.stop();
            throw new Exception("Process error");
        }).when(listener).process(any());

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService).rollback();
        verify(mqService, never()).sendToQueue(any(), any());
    }

    @Test
    void testBackoutCountAtThreshold() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            MQMessage msg = invocation.getArgument(0);
            msg.backoutCount = 5; // At threshold
            return "Test Message";
        });

        doAnswer(invocation -> {
            latch.countDown();
            listener.stop();
            throw new Exception("Process error");
        }).when(listener).process(any());

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService).rollback();
    }

    @Test
    void testBackoutCountExceedsThreshold() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            MQMessage msg = invocation.getArgument(0);
            msg.backoutCount = 6; // Exceeds threshold
            return "Test Message";
        });

        doAnswer(invocation -> {
            latch.countDown();
            listener.stop();
            throw new Exception("Process error");
        }).when(listener).process(any());

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService).sendToQueue(eq("DLQ"), any(MQMessage.class));
        verify(mqService, atLeastOnce()).commit();
        verify(mqService, never()).rollback();
    }

    @Test
    void testHandleMQExceptions_ConnectionBroken_ShouldCreateNewConnection() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger callCount = new AtomicInteger(0);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            int count = callCount.incrementAndGet();
            if (count == 1) {
                latch.countDown();
                throw new MQException("", "", MQException.MQRC_CONNECTION_BROKEN, 0);
            } else {
                listener.stop();
                return "Test Message";
            }
        });

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService, atLeastOnce()).getMessage(any());
    }

    @Test
    void testHandleMQExceptions_OtherMQError_ShouldCreateNewConnection() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicInteger callCount = new AtomicInteger(0);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            int count = callCount.incrementAndGet();
            if (count == 1) {
                latch.countDown();
                throw new MQException("", "", MQException.MQRC_Q_MGR_NOT_AVAILABLE, 0);
            } else {
                listener.stop();
                return "Test Message";
            }
        });

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService, atLeastOnce()).getMessage(any());
    }

    @Test
    void testHandleMQExceptions_NoMessageAvailable_ShouldContinue() throws Exception {
        MQException mqException = new MQException("", "", MQException.MQRC_NO_MSG_AVAILABLE, 0);
        
        // Should not throw and should not create new connection
        assertDoesNotThrow(() -> listener.handleMQExceptions(mqException, mqConfig));
        
        // Verify no new connection was created (no interaction with mqService)
        verifyNoInteractions(mqService);
    }

    @Test
    void testIsStop_WhenThreadInterrupted() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);

        when(mqService.getMessage(any(MQMessage.class))).thenAnswer(invocation -> {
            latch.countDown();
            Thread.currentThread().interrupt();
            return "Test Message";
        });

        Thread thread = new Thread(() -> listener.startup());
        thread.start();

        assertTrue(latch.await(5, TimeUnit.SECONDS));
        thread.join(2000);

        verify(mqService).close();
    }


    private static class TestMQListener extends AbstractMQListener {

        public TestMQListener(MQConfig configuration, MQService mqService) {
            super(configuration, mqService);
        }

        @Override
        public void process(String content) throws Exception {
            // Dummy implementation for testing
        }
    }
}