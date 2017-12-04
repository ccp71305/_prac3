package com.inttra.mercury.oceanschedules.util.thread;

import com.inttra.mercury.log.MDC_TAG;
import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

public class MdcThreadFactory implements ThreadFactory {
    private final Map<String,String> contextMap = MDC.getCopyOfContextMap();
    private final String MDC_IDENTIFIER = MDC_TAG.ID.getValue();

    public Thread newThread(final Runnable r) {
        return Executors.defaultThreadFactory().newThread(() -> {
            if (contextMap != null) {
                if (contextMap.containsKey(MDC_IDENTIFIER)) {
                    MDC.put(MDC_IDENTIFIER, contextMap.get(MDC_IDENTIFIER));
                } else {
                    MDC.put(MDC_IDENTIFIER, UUID.randomUUID().toString());
                }
            }
            try {
                r.run();
            } finally {
                if (contextMap != null) {
                    MDC.remove(MDC_IDENTIFIER);
                }
            }
        });
    }
}
