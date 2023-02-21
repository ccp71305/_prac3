package com.inttra.mercury.bkfeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.bkfeed.config.BookingApplicationConfig;
import com.inttra.mercury.common.listener.mq.AbstractMQListener;
import com.inttra.mercury.common.listener.mq.MQService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQListener extends AbstractMQListener {
    private BookingFeedTask task;

    @Inject
    public MQListener(BookingApplicationConfig configuration, MQService mqService,
                      BookingFeedTask task) {
        super(configuration.getMqPickupConfig(), mqService);
        this.task = task;
    }

    @Override
    public void process(String content) throws Exception {
        log.debug("Booking_Message -> " + content);
        task.processMessage(content, null);
    }
}
