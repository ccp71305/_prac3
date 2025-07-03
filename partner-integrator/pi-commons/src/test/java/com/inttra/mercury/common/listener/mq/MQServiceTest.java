package com.inttra.mercury.common.listener.mq;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.ibm.mq.MQException;
import com.ibm.mq.MQGetMessageOptions;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MQServiceTest {

    private MQQueueManager mqMgr;
    private MQQueue queue;
    private MQService mqService;

    @BeforeEach
    void setUp() throws Exception {
        mqMgr = mock(MQQueueManager.class);
        queue = mock(MQQueue.class);
        // Use the package-private constructor for testing
        mqService = new MQService(mqMgr, queue);
    }

    @Test
    void testGetMessage() throws Exception {
        // Create a dummy MQMessage with preset behavior.
        MQMessage mqMsg = new MQMessage() {
            @Override
            public int getDataLength() {
                return 11;
            }
            @Override
            public String readStringOfCharLength(int len) {
                return "Hello World";
            }
        };

        // Simulate queue.get(...) by doing nothing (side effect handled in our dummy MQMessage).
        doAnswer(invocation -> {
            // Optionally, you can set additional state on mqMsg here.
            return null;
        }).when(queue).get(any(MQMessage.class), any(MQGetMessageOptions.class));

        String result = mqService.getMessage(mqMsg);
        assert result.equals("Hello World");
    }

    @Test
    void testSendToQueue() throws Exception {
        // Prepare a dummy message.
        MQMessage mqMsg = new MQMessage();
        // Create a dummy putQueue to be returned from mqMgr.accessQueue.
        MQQueue putQueue = mock(MQQueue.class);
        when(mqMgr.accessQueue(any(String.class), anyInt(), any(), any(), any()))
                .thenReturn(putQueue);

        mqService.sendToQueue("TestQueue", mqMsg);
        // Verify that put was called on the returned queue.
        verify(putQueue).put(eq(mqMsg), any(MQPutMessageOptions.class));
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
        mqService.close();
        verify(queue).close();
        verify(mqMgr).close();
    }
}

