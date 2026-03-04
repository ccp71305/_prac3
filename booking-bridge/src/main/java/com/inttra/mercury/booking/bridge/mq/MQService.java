package com.inttra.mercury.booking.bridge.mq;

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
    private final static int PUT_OPTIONS = MQC.MQPMO_SYNCPOINT;
    protected MQQueue queue = null;
    protected MQQueueManager mqMgr = null;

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
        queue = mqMgr.accessQueue(qName, OPEN_OPTIONS_FOR_PUT,null, null, null);

        System.out.println(new StringBuffer(256).append(MQEnvironment.hostname).append(':').
                append(MQEnvironment.port).append('/').append(qmgrName).append('/').append(MQEnvironment.channel).
                append('/').append(qName).append(" successfully opened to put")); // need regardless logging level
    }

    protected MQService(MQConfig configuration, boolean skipInit) {
        // Do nothing, for test subclass only
    }

    public void sendToQueue(MQMessage retrievedMessage) throws Exception {
        MQPutMessageOptions pmo = new MQPutMessageOptions();
        //pmo.options = pmo.options | PUT_OPTIONS;
        //pmo.contextReference = queue;
        queue.put(retrievedMessage, pmo);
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
        log.info("Closing MQ queue manager");
        if(queue.isOpen()) {
            queue.close();
        }
        if(mqMgr.isOpen()) {
            mqMgr.close();
        }
        log.info("MQ queue manager closed");
    }

}

