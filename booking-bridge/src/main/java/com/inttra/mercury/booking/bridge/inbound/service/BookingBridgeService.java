package com.inttra.mercury.booking.bridge.inbound.service;

import com.ibm.mq.MQMessage;
import com.inttra.mercury.booking.bridge.common.event.EventLogger;
import com.inttra.mercury.booking.bridge.config.BookingBridgeConfig;
import com.inttra.mercury.booking.bridge.dao.XlogDetailDao;
import com.inttra.mercury.booking.bridge.model.XlogDetail;
import com.inttra.mercury.booking.bridge.mq.MQService;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponse;
import com.inttra.mercury.messageRegister.model.RegisterCreateResponseEnum;
import com.inttra.mercury.messageRegister.model.RegisterRequest;
import com.inttra.mercury.messageRegister.service.MessageRegisterService;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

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



    public void routeToDestination(String xlogId) {

        RegisterRequest registerRequest = new RegisterRequest("BRIDGE_"+xlogId, DEFAULT_START_TIMEOUT);
        try {
        RegisterCreateResponse registerCreateResponse = messageRegisterService.createMessageRegister(registerRequest);

         if(registerCreateResponse != null){
            if(registerCreateResponse.getResponse().equals(RegisterCreateResponseEnum.CREATED)){

                List<XlogDetail> xlogDetails = xlogDetailDao.findByXlogId(xlogId);

                if(xlogDetails != null && !xlogDetails.isEmpty()) {
                    XlogDetail xlogDetail = xlogDetails.get(0);
                    if (StringUtils.isNotBlank(xlogDetail.getXlogId())){
                        log.info("xlog already routed to mq:"+xlogDetail.getXlogId());
                    }
                }else{
                    //save to db
                    xlogDetailDao.save(XlogDetail.builder().createdDate(Date.from(Instant.now())).xlogId(xlogId).build());
                    MQMessage mqMessage = new MQMessage();
                    mqMessage.writeInt(xlogId.length());
                    mqMessage.writeBytes(xlogId);
                    mqService.sendToQueue("",mqMessage);

                }
                messageRegisterService.updateMessageRegister(registerRequest);
            }/*else{
                //do nothing
            }*/

         }
        } catch (Exception e) {
            messageRegisterService.updateMessageRegister(registerRequest);
            throw new RuntimeException(e); // TODO
        }


        //put to mq


    }
}
