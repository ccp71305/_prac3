package com.inttra.mercury.log;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import com.google.common.collect.ImmutableMap;
import java.util.Map;

/**
 * This class defines the layout of the log messaging for the
 * MercuryHttpRequestLog
 *
 */
public class MercuryHttpRequestLogLayout extends PatternLayoutBase<ILoggingEvent> {

    public MercuryHttpRequestLogLayout(LoggerContext context) {
        super();
        setContext(context);
        setPattern(buildPatternLayout());
    }

    @Override
    public Map<String, String> getDefaultConverterMap() {
        return ImmutableMap.of();
    }

    @Override
    public String doLayout(ILoggingEvent event) {
        return event.getFormattedMessage() + CoreConstants.LINE_SEPARATOR;
    }

    private String buildPatternLayout() {
        return "%d{HH:mm:ss.SSS} [%thread] %-5level %logger{36} HELLO - %msg%n";
    }
}
