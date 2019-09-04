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
import com.inttra.mercury.common.util.CMessageContext;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class BookingFeedTask extends CPartnerIntegratorListener {

    private BookingFeedHandler bookingFeedHandler;
    private MQSenderService mqService;
    private BookingApplicationConfig config;

    @Inject
    public BookingFeedTask(BookingFeedHandler bookingFeedHandler
            , BookingApplicationConfig config) {
        this.bookingFeedHandler = bookingFeedHandler;
        try {
            this.mqService = new MQSenderService(config);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        this.config = config;
    }

    protected CMessageContext process(String message, CMessageContext msgcontext) throws EException {
        if ("SO_CUSTOMER".equals(msgcontext.getDataFeedSubType().name())) {
            processSOMessage(message);
        } else {
            IFeedHandler handler = bookingFeedHandler;
            handler.process(msgcontext);
        }
        return msgcontext;
    }

    private void processSOMessage(String message) {
        MQMessage mqMessage = new MQMessage();
        try {
            mqMessage.writeString(message);
            mqService.sendToQueue(mqMessage);
            log.info("SO_CUSTOMER message is placed in queue :" + config.getMqSOConfig().getQueueName());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
