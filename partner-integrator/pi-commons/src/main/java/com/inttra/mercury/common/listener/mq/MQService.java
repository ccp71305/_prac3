package com.inttra.mercury.common.listener.mq;

import com.google.inject.Inject;
import com.ibm.mq.MQException;
import com.ibm.mq.MQGetMessageOptions;
import com.ibm.mq.MQMessage;
import com.ibm.mq.MQPutMessageOptions;
import com.ibm.mq.MQQueue;
import com.ibm.mq.MQQueueManager;
import com.ibm.mq.MQC;
import com.ibm.mq.MQEnvironment;

import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQService {

    private final static int OPEN_OPTIONS_FOR_GET = MQC.MQOO_INPUT_AS_Q_DEF;
    private final static int OPEN_OPTIONS_FOR_PUT = MQC.MQOO_INPUT_AS_Q_DEF | MQC.MQOO_OUTPUT;
    private final static int GET_OPTIONS = MQC.MQGMO_SYNCPOINT;
    private MQQueue queue;
    private MQQueueManager mqMgr;

    @Inject
    public MQService(MQConfig mqConf) throws Exception {

        MQEnvironment.hostname = mqConf.getHostName();
        MQEnvironment.channel = mqConf.getChannel();
        MQEnvironment.port = mqConf.getPort();
        MQEnvironment.userID = mqConf.getUserId();
        MQEnvironment.password = mqConf.getPassword();
        String qmgrName= mqConf.getQueueMgrName();
        mqMgr= new MQQueueManager(qmgrName);

        String qName= mqConf.getQueueName();
        MQException.logExclude(MQException.MQRC_NO_MSG_AVAILABLE);
        queue = mqMgr.accessQueue(qName, OPEN_OPTIONS_FOR_GET);

        System.out.println(new StringBuffer(256).append(MQEnvironment.hostname).append(':').
                append(MQEnvironment.port).append('/').append(qmgrName).append('/').append(MQEnvironment.channel).
                append('/').append(qName).append(" successfully opened to get")); // need regardless logging level
    }

    // Package-private constructor for testing purposes
    MQService(MQQueueManager mqMgr, MQQueue queue) {
        this.mqMgr = mqMgr;
        this.queue = queue;
    }

    public void sendToQueue(String queueName, MQMessage retrievedMessage) throws Exception {
        MQQueue myPutQueue = mqMgr.accessQueue(queueName, OPEN_OPTIONS_FOR_PUT,
                null, null, null);
        MQPutMessageOptions pmo = new MQPutMessageOptions();
        //pmo.options = pmo.options | PUT_OPTIONS;
        //pmo.contextReference = queue;
        myPutQueue.put(retrievedMessage, pmo);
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
