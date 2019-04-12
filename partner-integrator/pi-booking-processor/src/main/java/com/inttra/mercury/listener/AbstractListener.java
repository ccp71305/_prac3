package com.inttra.mercury.listener;

import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.inttra.mercury.NonRecoverableException;
import com.inttra.mercury.mq.MQService;
import com.inttra.mercury.booking.BookingPIApplicationConfig;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public abstract class AbstractListener implements Listener {
    protected final BookingPIApplicationConfig configuration;
    protected MQService mqService;
    protected volatile boolean _interrupted = false;

    AbstractListener(BookingPIApplicationConfig configuration, MQService mqservice) {
        this.mqService = mqservice;
        this.configuration = configuration;
    }

    public void shutdown(){
    }

    public void startup() {
        try {
            MQMessage retrievedMessage = null;
            while (!isStop()) {
                try {
                    long startTime = System.currentTimeMillis();
                    retrievedMessage = new MQMessage();
                    String content = mqService.getMessage(retrievedMessage);
                    log.info("Received message -" + content);

                    process(content);

                    mqService.commit();
                    log.info("Processed message in " + (System.currentTimeMillis() - startTime) +
                            "ms - " + retrievedMessage.messageId);
                } catch (MQException ex) {
                    handleMQExceptions(ex, configuration);
                } catch (NonRecoverableException ex) {
                    try {
                        handleNonRecoverableException(ex, retrievedMessage, configuration);
                    } catch (MQException mqEx) {
                        handleMQExceptions(mqEx, configuration);
                    }
                } catch (Exception ex) {
                    try {
                        handleException(ex, retrievedMessage, configuration);
                    } catch (MQException mqEx) {
                        handleMQExceptions(mqEx, configuration);
                    }
                }
            }
        } catch (Exception ex) {
            log.error("Exception in AbstractListener :" + ex);
        } finally {
            try {
                mqService.close();
            } catch (Exception e) {
                log.warn("Exception while closing :" + e);
            }
        }
        log.info("Bridge service is being shutdown...");
    }

    public void handleMQExceptions(MQException mqex, BookingPIApplicationConfig configuration) throws Exception {
        if (mqex.reasonCode == MQException.MQRC_NO_MSG_AVAILABLE) {
            log.trace("no message found");
        } else if (mqex.reasonCode == MQException.MQRC_CONNECTION_BROKEN) {
            log.info("MQRC_CONNECTION_BROKEN Exception; will create new connection");
            mqService = new MQService(configuration);
        } else {
            throw mqex;
        }
    }

    public abstract void process(String content) throws Exception;

    private void handleNonRecoverableException(Throwable throwable, MQMessage retrievedMessage, BookingPIApplicationConfig configuration)
            throws Exception {
        log.error("Error in AbstractListener -" + throwable.getMessage());
        mqService.sendToQueue(configuration.getMqPickupConfig().getBackoutQueue(), retrievedMessage);
        log.error("Message moved to Backout queue");
        mqService.commit();
    }

    private void handleException(Throwable throwable, MQMessage retrievedMessage, BookingPIApplicationConfig configuration)
            throws Exception {
        int boThresh = configuration.getMqPickupConfig().getBackoutThreshold();
        if (retrievedMessage.backoutCount <= boThresh) {
            log.warn("BackoutCount: " + retrievedMessage.backoutCount + " of " + boThresh);
            mqService.rollback();
        } else {
            log.error("Error in AbstractListener -" + throwable.getMessage());
            mqService.sendToQueue(configuration.getMqPickupConfig().getBackoutQueue(), retrievedMessage);
            log.info("Message is poison, moved to DLQ - " + configuration.getMqPickupConfig().getBackoutQueue());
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
