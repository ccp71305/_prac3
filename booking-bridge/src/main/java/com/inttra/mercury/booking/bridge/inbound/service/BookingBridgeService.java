package com.inttra.mercury.booking.bridge.inbound.service;

import com.ibm.mq.MQException;
import com.ibm.mq.MQMessage;
import com.inttra.mercury.booking.bridge.common.event.EventGenerator;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.dao.XlogDetailDao;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.booking.bridge.mq.MQConfig;
import com.inttra.mercury.booking.bridge.mq.MQService;
import com.inttra.mercury.booking.bridge.networkservices.messageRegister.MessageRegisterService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.LocalDate;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Singleton
@Slf4j
public class BookingBridgeService {


    private XlogDetailDao xlogDetailDao;
    private EventLogger eventLogger;
    private BookingBridgeConfig config;
    private MessageRegisterService messageRegisterService;
    private MQService mqService;
    public final int DELAY_RETRY_CONNECTION_IN_MS = 60000;

    @Inject
    public BookingBridgeService(
            XlogDetailDao xlogDetailDao,
            EventLogger eventLogger,
            BookingBridgeConfig config,
            MessageRegisterService messageRegisterService,
            MQService mqService) {
        this.xlogDetailDao = xlogDetailDao;
        this.eventLogger = eventLogger;
        this.config = config;
        this.messageRegisterService = messageRegisterService;
        this.mqService = mqService;
    }



    public void routeToDestination(String xlogId, Map<String, String> tokens) {
        String messageKey = "BRIDGE_" + xlogId;
        boolean registerCreateResponse = false;
        try {
            tokens.put(EventGenerator.TOKEN_XLOG_ID,xlogId );
            registerCreateResponse = messageRegisterService.lockMessage(messageKey,tokens);
            //check if response = CREATED - locked in message register table
            if(registerCreateResponse){

                List<XlogDetail> xlogDetails = xlogDetailDao.findByXlogId(xlogId);

                if(xlogDetails != null && !xlogDetails.isEmpty()) {
                    XlogDetail xlogDetail = xlogDetails.get(0);
                    if (StringUtils.isNotBlank(xlogDetail.getXlogId())){
                        log.info("Xlog already routed to mq:"+xlogDetail.getXlogId());
                        tokens.put(EventGenerator.TOKEN_ROUTING_STATUS,"IGNORED");
                        tokens.put(EventGenerator.TOKEN_IGNORED,"true");
                    }
                }else{
                    String queueName = config.getMqConfig().getQueueName();
                    MQMessage mqMessage = new MQMessage();
                    mqMessage.writeString(xlogId);
                    mqService.sendToQueue(mqMessage);
                    mqService.commit();
                    log.info("Routed to MQ successfully:"+xlogId);
                    //save to db
                    tokens.put(EventGenerator.TOKEN_ROUTING_STATUS,"ROUTED");
                    tokens.put(EventGenerator.TOKEN_IGNORED,"false");
                    tokens.put(EventGenerator.DROP_OFF_QUEUE,queueName);
                    xlogDetailDao.save(XlogDetail.builder().createdDate(Date.from(Instant.now())).xlogId(xlogId).expiresOn(calcExpiresOn()).build());
                    log.info("Details Saved to DB successfully:"+xlogId);
                }
            }
            else{
                tokens.put(EventGenerator.TOKEN_ROUTING_STATUS,"IGNORED");
                tokens.put(EventGenerator.TOKEN_IGNORED,"true");
            }

        }catch (MQException mqException) {
            log.error("MQException occurred for xlogId : "+xlogId,mqException);
            handleMQExceptions(mqException, config.getMqConfig());
            throw new RuntimeException(mqException);
        } catch (Exception ex) {
            log.error("Exception occurred for xlogId : "+xlogId,ex);
            throw new RuntimeException(ex);
        }
        finally {
            if(registerCreateResponse) {
                messageRegisterService.releaseLock(messageKey);
            }
        }

    }

    static final Date calcExpiresOn() {
        LocalDate expiresOn = new LocalDate().plusDays(7);
        return expiresOn.toDate();
    }

    public void handleMQExceptions(MQException mqex, MQConfig configuration) {
        log.error("reasoncode : "+mqex.reasonCode);
        mqService = createNewConnection(configuration);
    }


    private MQService createNewConnection(MQConfig configuration){
        boolean stop = false;
        MQService mqService= null;
        while(!stop) {
            try {
                log.info("Trying to get new connection...");
                mqService = new MQService(configuration);
                break;
            } catch (Exception e) {
                try {
                    log.info("Retry for new connection in ms :" + DELAY_RETRY_CONNECTION_IN_MS);
                    Thread.sleep(DELAY_RETRY_CONNECTION_IN_MS);
                } catch (InterruptedException ignoreException) {
                    log.error("InterruptedException", ignoreException);
                }
            }
        }
        return mqService;
    }
}
