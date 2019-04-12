package com.inttra.mercury.listener;

import com.inttra.mercury.ejb.bkfeed.bean.CBookingFeedMDB;
import com.inttra.mercury.mq.MQService;
import com.inttra.mercury.booking.BookingPIApplicationConfig;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;

@Slf4j
public class BridgeListener extends AbstractListener {
    private static final String DATE_TIME_PATTERN = "yyyy-MM-dd HH:mm:ss.SS";
    private Clock clock;

    public BridgeListener(BookingPIApplicationConfig configuration, MQService mqService,
                          Clock clock) {
        super(configuration, mqService);
        this.clock = clock;
    }

    @Override
    public void process(String content) throws Exception {
        log.info("Content -> " + content);
        new CBookingFeedMDB().processMessage(content, null);
        log.info("DOne -> ");
    }

}
