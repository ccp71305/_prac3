package com.inttra.mercury.blfeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.blfeed.config.BLApplicationConfig;
import com.inttra.mercury.common.listener.mq.AbstractMQListener;
import com.inttra.mercury.common.listener.mq.MQService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class MQListener extends AbstractMQListener {
    private BLFeedTask task;

    @Inject
    public MQListener(BLApplicationConfig configuration, MQService mqService,
                      BLFeedTask task) {
        super(configuration.getMqPickupConfig(), mqService);
        this.task = task;
    }

    @Override
    public void process(String content) throws Exception {
        log.debug("BL_Message -> " + content);
        task.processMessage(content, null);
    }
}
