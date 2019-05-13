package com.inttra.mercury.bkfeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.config.BookingPIApplicationConfig;
import com.inttra.mercury.common.listener.mq.AbstractMQListener;
import com.inttra.mercury.common.listener.mq.MQService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQListener extends AbstractMQListener {
    private CBookingFeedTask task;

    @Inject
    public MQListener(BookingPIApplicationConfig configuration, MQService mqService,
                      CBookingFeedTask task) {
        super(configuration.getMqPickupConfig(), mqService);
        this.task = task;
    }

    @Override
    public void process(String content) throws Exception {
        log.info("Booking_Message -> " + content);
        task.processMessage(content, null);
    }
}
