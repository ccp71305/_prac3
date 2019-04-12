package com.inttra.mercury.mq;

import com.ibm.mq.MQException;
import com.ibm.mq.MQGetMessageOptions;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import com.ibm.msg.client.wmq.v6.base.internal.MQC;
import com.inttra.mercury.booking.BookingPIApplicationConfig;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQService {

    private final static int OPEN_OPTIONS_FOR_GET = MQC.MQOO_INPUT_AS_Q_DEF;
    private final static int OPEN_OPTIONS_FOR_PUT = MQC.MQOO_INPUT_AS_Q_DEF | MQC.MQOO_OUTPUT;
    private final static int GET_OPTIONS = MQC.MQGMO_SYNCPOINT;
    private final static int PUT_OPTIONS = MQC.MQPMO_SYNCPOINT;
    private MQQueue queue = null;
    private MQQueueManager mqMgr = null;

    public MQService(BookingPIApplicationConfig configuration) throws Exception {
        mqMgr = getMQManager(
                configuration.getMqPickupConfig().getHostName(),
                configuration.getMqPickupConfig().getChannel(),
                configuration.getMqPickupConfig().getPort(),
                configuration.getMqPickupConfig().getUserId(),
                configuration.getMqPickupConfig().getPassword(),
                configuration.getMqPickupConfig().getQueueMgrName());
        MQException.logExclude(MQException.MQRC_NO_MSG_AVAILABLE);
        log.info("Queue Manager connection obtained - " + configuration.getMqPickupConfig().getQueueMgrName());
        openQueueForGet(configuration.getMqPickupConfig().getQueueName());
        log.info("Queue opened - " + configuration.getMqPickupConfig().getQueueName());
    }

    private MQQueueManager getMQManager(String hostName, String channel, int port,
                                        String userId, String password, String queueMgrName)
            throws Exception {
        com.ibm.mq.MQEnvironment.hostname = hostName;
        com.ibm.mq.MQEnvironment.channel = channel;
        com.ibm.mq.MQEnvironment.port = port;
        com.ibm.mq.MQEnvironment.userID = userId;
        com.ibm.mq.MQEnvironment.password = password;
        return new MQQueueManager(queueMgrName);
    }

    public void sendToQueue(String queueName, MQMessage retrievedMessage) throws Exception {
        MQQueue myPutQueue = mqMgr.accessQueue(queueName, OPEN_OPTIONS_FOR_PUT,
                null, null, null);
        MQPutMessageOptions pmo = new MQPutMessageOptions();
        pmo.options = pmo.options | PUT_OPTIONS;
        pmo.contextReference = queue;
        myPutQueue.put(retrievedMessage, pmo);
    }

    private void openQueueForGet(String queueName) throws Exception {
        queue = mqMgr.accessQueue(queueName, OPEN_OPTIONS_FOR_GET);
    }

    public String getMessage(MQMessage retrievedMessage) throws Exception {
        MQGetMessageOptions mm = new MQGetMessageOptions();
        mm.options = GET_OPTIONS;
        queue.get(retrievedMessage, mm);
        return retrievedMessage.readStringOfCharLength(retrievedMessage.getDataLength());
    }

    public void commit() throws Exception {
        mqMgr.commit();
    }

    public void rollback() throws Exception {
        mqMgr.backout();
    }

    public void close() throws Exception {
        queue.close();
        mqMgr.close();
    }
}

