package com.inttra.mercury.bkfeed.listener;

import com.google.inject.Inject;
import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import com.ibm.msg.client.wmq.v6.base.internal.MQC;
import com.inttra.mercury.bkfeed.config.BookingApplicationConfig;
import com.inttra.mercury.common.listener.mq.MQConfig;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQSenderService {
    private final static int OPEN_OPTIONS_FOR_PUT = MQC.MQOO_INPUT_AS_Q_DEF | MQC.MQOO_OUTPUT;
    private final static int PUT_OPTIONS = MQC.MQPMO_SYNCPOINT;
    private MQQueueManager mqMgr = null;
    private MQQueue myPutQueue = null;

    @Inject
    public MQSenderService(BookingApplicationConfig bkAppConfig) throws Exception {
        MQConfig mqConfig = bkAppConfig.getMqPickupConfig();
        mqMgr = getMQManager(
                mqConfig.getHostName(),
                mqConfig.getChannel(),
                mqConfig.getPort(),
                mqConfig.getUserId(),
                mqConfig.getPassword(),
                mqConfig.getQueueMgrName());
        MQException.logExclude(MQException.MQRC_NO_MSG_AVAILABLE);
        log.info("Queue Manager connection obtained - " + mqConfig.getQueueMgrName());
        openQueueForPut(bkAppConfig.getMqSOConfig().getQueueName());
        log.info("Queue opened for Put - " + bkAppConfig.getMqSOConfig().getQueueName());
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

    public void sendToQueue(MQMessage retrievedMessage) throws Exception {
        MQPutMessageOptions pmo = new MQPutMessageOptions();
        myPutQueue.put(retrievedMessage, pmo);
    }

    private void openQueueForPut(String queueName) throws Exception {
        myPutQueue = mqMgr.accessQueue(queueName, OPEN_OPTIONS_FOR_PUT,
                null, null, null);
    }
}