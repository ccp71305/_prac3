package com.inttra.mercury.oceanschedules.util.thread;

import com.inttra.mercury.log.MDC_TAG;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;

@Slf4j
public class MdcThreadFactory implements ThreadFactory {
    private static final String MDC_IDENTIFIER = MDC_TAG.ID.getValue();
    private final Map<String,String> contextMap = MDC.getCopyOfContextMap();

    public Thread newThread(final Runnable r) {
        return Executors.defaultThreadFactory().newThread(() -> {
            String mdcValue;
            if (contextMap != null && contextMap.containsKey(MDC_IDENTIFIER)) {
                mdcValue = contextMap.get(MDC_IDENTIFIER);
            } else {
                mdcValue = UUID.randomUUID().toString();
                log.warn("MDC map is null or value is missing for key {}. Setting MDC value to: {}", MDC_IDENTIFIER, mdcValue);
            }
            MDC.put(MDC_IDENTIFIER, mdcValue);
            try {
                r.run();
            } finally {
                try {
                    MDC.remove(MDC_IDENTIFIER);
                } catch (Exception e) {
                    log.warn("Unexpected error removing MDC key", FunctionUtils.throwableToString(e));
                }
            }
        });
    }
}
