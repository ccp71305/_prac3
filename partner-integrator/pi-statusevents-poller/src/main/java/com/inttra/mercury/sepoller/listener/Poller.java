package com.inttra.mercury.sepoller.listener;

import com.inttra.mercury.common.listener.mq.Listener;
import com.inttra.mercury.sepoller.scheduler.StatusEventDataFeedExportJob;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

@Slf4j
public class Poller implements Listener {
    protected final Map<String, String> config;
    protected volatile boolean _interrupted = false;
    protected StatusEventDataFeedExportJob job;

    public Poller(Map<String,String> config, StatusEventDataFeedExportJob job) {
        this.config = config;
        this.job = job;
    }

    public void shutdown() {
    }

    public void startup() {
        job.init();
        while (!isStop()) {
            try {
                long startTime = System.currentTimeMillis();
                job.execute();
                int delay  = Integer.parseInt(config.get("delay_ms"));
                Thread.sleep(delay);
                log.debug("Processed message in " + (System.currentTimeMillis() - startTime) + "ms");
            } catch (Exception ex) {
                log.error("Error in Poller", ex);
            }
        }
        log.info("Poller will be shutdown...");
    }

    public void stop() {
        _interrupted = true;
    }

    private boolean isStop() {
        return Thread.currentThread().isInterrupted() || _interrupted;
    }
}
