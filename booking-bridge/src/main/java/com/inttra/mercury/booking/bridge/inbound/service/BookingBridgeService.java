package com.inttra.mercury.booking.bridge.inbound.service;

import com.ibm.mq.MQMessage;
import com.inttra.mercury.booking.bridge.common.event.Event;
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

@Singleton
@Slf4j
public class BookingBridgeService {


    private XlogDetailDao xlogDetailDao;
    private EventLogger eventLogger;
    private BookingBridgeConfig config;
    private MessageRegisterService messageRegisterService;
    private MQService mqService;
    private static final int DEFAULT_START_TIMEOUT = 5 * 60;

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



    public void routeToDestination(String xlogId, Event inbound) {
        String messageKey = "BRIDGE_" + xlogId;
        try {
            boolean registerCreateResponse = messageRegisterService.lockMessage(messageKey);

         if(registerCreateResponse){

                List<XlogDetail> xlogDetails = xlogDetailDao.findByXlogId(xlogId);

                if(xlogDetails != null && !xlogDetails.isEmpty()) {
                    XlogDetail xlogDetail = xlogDetails.get(0);
                    if (StringUtils.isNotBlank(xlogDetail.getXlogId())){
                        log.info("xlog already routed to mq:"+xlogDetail.getXlogId());

                    }
                }else{
                    MQMessage mqMessage = new MQMessage();
                    mqMessage.writeString(xlogId);
                    mqService.sendToQueue(config.getMqPickupConfig().getQueueName(),mqMessage);
                    mqService.commit();
                    log.info("Routed to MQ successfully:"+xlogId);
                    //save to db
                    xlogDetailDao.save(XlogDetail.builder().createdDate(Date.from(Instant.now())).xlogId(xlogId).expiresOn(calcExpiresOn()).build());
                    log.info("Details Saved to DB successfully:"+xlogId);
                }
                messageRegisterService.releaseLock(messageKey);
         }
          /*else{
                //do nothing
            }*/

        } catch (Exception e) {
            messageRegisterService.releaseLock(messageKey);
            throw new RuntimeException(e); // TODO
        }

    }

    static final Date calcExpiresOn() {
        LocalDate expiresOn = new LocalDate().plusDays(7);
        return expiresOn.toDate();
    }
}
