/*
 * @author rvk002
 */
package com.inttra.mercury.bkfeed.listener;

import com.google.inject.Inject;
import com.ibm.mq.MQMessage;
import com.inttra.mercury.bkfeed.config.BookingApplicationConfig;
import com.inttra.mercury.bkfeed.handler.impl.BookingFeedHandler;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.handler.IFeedHandler;
import com.inttra.mercury.common.listener.CPartnerIntegratorListener;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingFeedTask extends CPartnerIntegratorListener {

    private BookingFeedHandler bookingFeedHandler;
    private MQService mqService;
    private BookingApplicationConfig config;

    @Inject
    public BookingFeedTask(BookingFeedHandler bookingFeedHandler
            , MQService mqService
            , BookingApplicationConfig config) {
        this.bookingFeedHandler = bookingFeedHandler;
        this.mqService = mqService;
        this.config = config;
    }

    protected CMessageContext process(String message, CMessageContext msgcontext) throws EException {
        log.debug("[Method Entry][process]");
        if ("SO_CUSTOMER".equals(msgcontext.getDataFeedSubType().name())) {
            processSOMessage(message);
        } else {
            IFeedHandler handler = bookingFeedHandler;
            handler.process(msgcontext);
        }
        log.debug("[Method Exit][process]");
        return msgcontext;
    }

    private void processSOMessage(String message){
        MQMessage mqMessage = new MQMessage();
        try {
            mqMessage.writeString(message);
            mqService.sendToQueue(config.getMqSOConfig().getQueueName(),
                    mqMessage);
            log.info("SO_CUSTOMER message is placed in queue :" + config.getMqSOConfig().getQueueName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
