/*
 * @author rvk002
 */
package com.inttra.mercury.bkfeed.listener;

import com.google.inject.Inject;
import com.ibm.mq.MQMessage;
import com.inttra.mercury.bkfeed.config.BookingPIApplicationConfig;
import com.inttra.mercury.bkfeed.handler.impl.CBookingFeedHandler;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.IFeedHandler;
import com.inttra.mercury.common.listener.CPartnerIntegratorListener;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

import java.io.IOException;

@Slf4j
public class CBookingFeedTask extends CPartnerIntegratorListener {

    private CBookingFeedHandler bookingFeedHandler;
    private MQService mqService;
    private BookingPIApplicationConfig config;

    @Inject
    public CBookingFeedTask(CBookingFeedHandler bookingFeedHandler
            , MQService mqService
            , BookingPIApplicationConfig config ) {
        this.bookingFeedHandler = bookingFeedHandler;
        this.mqService = mqService;
        this.config = config;
    }

    protected CMessageContext process(String message, CMessageContext msgcontext) throws EException {
        log.debug("[Method Entry][process]");
        if ("SO_CUSTOMER".equals(msgcontext.getDataFeedSubType().name())) {
            MQMessage mqMessage = new MQMessage();
            try {
                mqMessage.writeString(message);
                mqService.sendToQueue(config.getMqSOConfig().getQueueName(),
                        mqMessage);
                log.info("The message is placed in queue :" + config.getMqSOConfig().getQueueName());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            IFeedHandler handler = bookingFeedHandler;
            handler.process(msgcontext);
        }
        log.debug("[Method Exit][process]");
        return msgcontext;
    }
}
