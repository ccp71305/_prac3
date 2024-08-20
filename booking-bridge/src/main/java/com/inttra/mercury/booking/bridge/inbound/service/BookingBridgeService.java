package com.inttra.mercury.booking.bridge.inbound.service;

import com.ibm.mq.MQMessage;
import com.inttra.mercury.booking.bridge.common.event.EventGenerator;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.dao.XlogDetailDao;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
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
        try {
            tokens.put(EventGenerator.TOKEN_XLOG_ID,xlogId );
            boolean registerCreateResponse = messageRegisterService.lockMessage(messageKey,tokens);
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
                    mqService.sendToQueue(queueName,mqMessage);
                    mqService.commit();
                    log.info("Routed to MQ successfully:"+xlogId);
                    //save to db
                    tokens.put(EventGenerator.TOKEN_ROUTING_STATUS,"ROUTED");
                    tokens.put(EventGenerator.TOKEN_IGNORED,"false");
                    tokens.put(EventGenerator.DROP_OFF_QUEUE,queueName);
                    xlogDetailDao.save(XlogDetail.builder().createdDate(Date.from(Instant.now())).xlogId(xlogId).expiresOn(calcExpiresOn()).build());
                    log.info("Details Saved to DB successfully:"+xlogId);
                }
                messageRegisterService.releaseLock(messageKey);
         }
          else{
             tokens.put(EventGenerator.TOKEN_ROUTING_STATUS,"IGNORED");
             tokens.put(EventGenerator.TOKEN_IGNORED,"true");
            }

        } catch (Exception e) {
            log.error("Exception occurred for xlogId : "+xlogId,e);
            messageRegisterService.releaseLock(messageKey);
            throw new RuntimeException(e);
        }

    }

    static final Date calcExpiresOn() {
        LocalDate expiresOn = new LocalDate().plusDays(7);
        return expiresOn.toDate();
    }
}
