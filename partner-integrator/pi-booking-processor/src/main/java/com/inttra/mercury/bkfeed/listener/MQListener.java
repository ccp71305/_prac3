package com.inttra.mercury.bkfeed.listener;

import com.inttra.mercury.bkfeed.config.BookingPIApplicationConfig;
import com.inttra.mercury.common.listener.AbstractMQListener;
import com.inttra.mercury.common.listener.MQService;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;

@Slf4j
public class MQListener extends AbstractMQListener {
    private Clock clock;

    public MQListener(BookingPIApplicationConfig configuration, MQService mqService,
                      Clock clock) {
        super(configuration.getMqPickupConfig(), mqService);
        this.clock = clock;
}

    @Override
    public void process(String content) throws Exception {
        log.info("Content -> " + content);
        new CBookingFeedTask().processMessage(content, null);
        log.info("DOne -> ");
    }
}
