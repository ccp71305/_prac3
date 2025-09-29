package com.inttra.mercury.booking.bridge.mq;

import com.ibm.mq.MQGetMessageOptions;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MQServiceTest {

    private MQQueueManager mqMgr;
    private MQQueue queue;
    private MQService mqService;
    MQConfig mqConfig;

    @BeforeEach
    void setUp() {
        mqConfig = new MQConfig();
        mqMgr = mock(MQQueueManager.class);
        queue = mock(MQQueue.class);
        mqService = new TestableMQService(mqConfig, mqMgr, queue);
    }

    @Test
    void testGetMessage() throws Exception {
        MQMessage mqMsg = new MQMessage() {
            @Override
            public int getDataLength() { return 11; }
            @Override
            public String readStringOfCharLength(int len) { return "Hello World"; }
        };
        doAnswer(invocation -> null).when(queue).get(any(MQMessage.class), any(MQGetMessageOptions.class));
        String result = mqService.getMessage(mqMsg);
        assert result.equals("Hello World");
    }

    @Test
    void testSendToQueue() throws Exception {
        MQMessage mqMsg = new MQMessage();
        mqService.sendToQueue(mqMsg);
        verify(queue).put(eq(mqMsg), any(MQPutMessageOptions.class));
    }

    @Test
    void testCommit() throws Exception {
        mqService.commit();
        verify(mqMgr).commit();
    }

    @Test
    void testRollback() throws Exception {
        mqService.rollback();
        verify(mqMgr).backout();
    }

    @Test
    void testClose() throws Exception {
        when(queue.isOpen()).thenReturn(true);
        when(mqMgr.isOpen()).thenReturn(true);
        mqService.close();
        verify(queue).close();
        verify(mqMgr).close();
    }

    // Testable subclass to inject mocks and avoid real MQ connection
    static class TestableMQService extends MQService {
        TestableMQService(MQConfig config, MQQueueManager mqMgr, MQQueue queue) {
            super(config, true); // Call protected constructor
            this.mqMgr = mqMgr;
            this.queue = queue;
        }
    }
}
