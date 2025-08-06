package com.inttra.mercury.common.listener.mq;

import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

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
        listener = new TestMQListener(mqConfig, mqService);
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