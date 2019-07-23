package com.inttra.mercury.sifeed.listener.listener;

import com.google.inject.Inject;
import com.inttra.mercury.common.listener.mq.AbstractMQListener;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.sifeed.config.SIApplicationConfig;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQListener extends AbstractMQListener {
    private SIFeedTask task;

    @Inject
    public MQListener(SIApplicationConfig configuration, MQService mqService,
                      SIFeedTask task) {
        super(configuration.getMqPickupConfig(), mqService);
        this.task = task;
    }

    @Override
    public void process(String content) throws Exception {
        log.info("Booking_Message -> " + content);
        task.processMessage(content, null);
    }
}
