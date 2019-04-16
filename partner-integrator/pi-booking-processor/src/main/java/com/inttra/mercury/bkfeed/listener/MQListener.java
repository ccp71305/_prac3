package com.inttra.mercury.bkfeed.listener;

import com.inttra.mercury.bkfeed.config.BookingPIApplicationConfig;
import com.inttra.mercury.common.listener.AbstractMQListener;
import com.inttra.mercury.common.listener.MQService;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;

@Slf4j
public class MQListener extends AbstractMQListener {
    private Clock clock;
    private CBookingFeedTask task;

    public MQListener(BookingPIApplicationConfig configuration, MQService mqService,
                      Clock clock,
                      CBookingFeedTask task) {
        super(configuration.getMqPickupConfig(), mqService);
        this.clock = clock;
        this.task = task;
    }

    @Override
    public void process(String content) throws Exception {
        log.info("Content -> " + content);
        task.processMessage(content, null);
        log.info("DOne -> ");
    }
}
