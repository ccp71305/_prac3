package com.inttra.mercury.bkfeed.listener;

import com.google.inject.Inject;
import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import com.ibm.mq.MQC;
import com.ibm.mq.MQEnvironment;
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

        MQConfig mqConf = bkAppConfig.getMqPickupConfig();
        MQEnvironment.hostname = mqConf.getHostName();
        MQEnvironment.channel = mqConf.getChannel();
        MQEnvironment.port = mqConf.getPort();
        MQEnvironment.userID = mqConf.getUserId();
        MQEnvironment.password = mqConf.getPassword();
        String qmgrName= mqConf.getQueueMgrName();
        mqMgr= new MQQueueManager(qmgrName);

        String qName= bkAppConfig.getMqSOConfig().getQueueName();
        MQException.logExclude(MQException.MQRC_NO_MSG_AVAILABLE);

        myPutQueue = mqMgr.accessQueue(qName, OPEN_OPTIONS_FOR_PUT, null, null, null);

        System.out.println(new StringBuffer(256).append(MQEnvironment.hostname).append(':').
                append(MQEnvironment.port).append('/').append(qmgrName).append('/').append(MQEnvironment.channel).
                append('/').append(qName).append(" successfully opened to put")); // need regardless logging level
    }

    public void sendToQueue(MQMessage retrievedMessage) throws Exception {
        MQPutMessageOptions pmo = new MQPutMessageOptions();
        myPutQueue.put(retrievedMessage, pmo);
    }
}
