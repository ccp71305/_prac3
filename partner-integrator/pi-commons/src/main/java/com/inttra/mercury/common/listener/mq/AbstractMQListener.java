package com.inttra.mercury.common.listener.mq;

import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.inttra.mercury.common.exception.NonRecoverableException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractMQListener implements Listener {
    protected final MQConfig configuration;
    protected MQService mqService;
    protected volatile boolean _interrupted = false;
    public final int DELAY_RETRY_CONNECTION_IN_MS = 60000;

    public AbstractMQListener(MQConfig configuration, MQService mqservice) {
        this.mqService = mqservice;
        this.configuration = configuration;
    }

    public void shutdown() {
    }

    public void startup() {
        try {
            MQMessage retrievedMessage = null;
            while (!isStop()) {
                try {
                    long startTime = System.currentTimeMillis();
                    retrievedMessage = new MQMessage();
                    String content = mqService.getMessage(retrievedMessage);
                    log.debug("Received message -" + content);
                    process(content);
                    mqService.commit();
                    log.debug("Processed message in " + (System.currentTimeMillis() - startTime) +
                            "ms - " + retrievedMessage.messageId);
                } catch (MQException ex) {
                    handleMQExceptions(ex, configuration);
                } catch (Exception ex) {
                    try {
                        handleException(ex, retrievedMessage, configuration);
                    } catch (MQException mqEx) {
                        handleMQExceptions(mqEx, configuration);
                    }
                } /*catch (Exception ex) {
                    try {
                        handleException(ex, retrievedMessage, configuration);
                    } catch (MQException mqEx) {
                        handleMQExceptions(mqEx, configuration);
                    }
                }*/
            }
        } catch (Exception ex) {
            log.error("Exception in AbstractMQListener :" + ex);
        } finally {
            try {
                mqService.close();
            } catch (Exception e) {
                log.warn("Exception while closing :" + e);
            }
        }
        log.info("MQ Listener service is being shutdown...");
    }

    public void handleMQExceptions(MQException mqex, MQConfig configuration) throws Exception {
        if (mqex.reasonCode == MQException.MQRC_NO_MSG_AVAILABLE) {
            log.trace("no message found");
        } else if (mqex.reasonCode == MQException.MQRC_CONNECTION_BROKEN) {
            log.error("MQRC_CONNECTION_BROKEN Exception; will create new connection");
            mqService = createNewConnection();
        } else {
            log.error("MQ Error; will create new connection", mqex);
            mqService = createNewConnection();
        }
    }

    private MQService createNewConnection(){
        boolean stop = false;
        MQService mqService= null;
        while(!stop) {
            try {
                log.info("tring to get new connection...");
                mqService = new MQService(configuration);
                break;
            } catch (Exception e) {
                try {
                    log.info("retry for new connection in ms :" + DELAY_RETRY_CONNECTION_IN_MS);
                    Thread.sleep(DELAY_RETRY_CONNECTION_IN_MS);
                } catch (InterruptedException ignoreException) {}
            }
        }
        return mqService;
    }

    public abstract void process(String content) throws Exception;

    private void handleNonRecoverableException(Throwable throwable, MQMessage retrievedMessage, MQConfig configuration)
            throws Exception {
        log.error("Error in AbstractMQListener -" + throwable.getMessage());
        mqService.sendToQueue(configuration.getBackoutQueue(), retrievedMessage);
        log.error("Message moved to Backout queue");
        mqService.commit();
    }

    private void handleException(Throwable throwable, MQMessage retrievedMessage, MQConfig configuration)
            throws Exception {
        int boThresh = configuration.getBackoutThreshold();
        if (retrievedMessage.backoutCount <= boThresh) {
            log.warn("BackoutCount: " + retrievedMessage.backoutCount + " of " + boThresh);
            mqService.rollback();
        } else {
            log.error("Error in AbstractMQListener -" + throwable.getMessage());
            mqService.sendToQueue(configuration.getBackoutQueue(), retrievedMessage);
            log.info("Message is poison, moved to DLQ - " + configuration.getBackoutQueue());
            mqService.commit();
        }
    }

    public void stop() {
        _interrupted = true;
    }

    private boolean isStop() {
        return Thread.currentThread().isInterrupted() || _interrupted;
    }
}
