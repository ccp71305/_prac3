package com.inttra.mercury.sefeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.common.listener.mq.AbstractMQListener;
import com.inttra.mercury.common.listener.mq.MQService;
import com.inttra.mercury.sefeed.config.StatusEventPIApplicationConfig;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQListener extends AbstractMQListener {
    private CStatusEventFeedTask task;

    @Inject
    public MQListener(StatusEventPIApplicationConfig configuration, MQService mqService,
                      CStatusEventFeedTask task) {
        super(configuration.getMqPickupConfig(), mqService);
        this.task = task;
    }

    @Override
    public void process(String content) throws Exception {
        log.debug("Message -> " + content);
        task.processMessage(content, null);
    }
}
