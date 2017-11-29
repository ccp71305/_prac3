package com.inttra.mercury.oceanschedules.util.thread;

import org.slf4j.MDC;

import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class MdcThreadFactory implements ThreadFactory {
    private final Map<String,String> contextMap = MDC.getCopyOfContextMap();

    public Thread newThread(final Runnable r) {
        return Executors.defaultThreadFactory().newThread(() -> {
            if (contextMap != null) {
                MDC.put("ID",contextMap.get("ID"));
            }
            try {
                r.run();
            } finally {
                if (contextMap != null) {
                    MDC.remove("ID");
                }
            }
        });
    }
}
