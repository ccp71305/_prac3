package com.inttra.mercury.log;

import ch.qos.logback.classic.*;
import ch.qos.logback.classic.spi.*;
import ch.qos.logback.core.spi.*;
import com.google.common.collect.ImmutableList;
import io.dropwizard.logging.*;
import io.dropwizard.logging.async.AsyncAppenderFactory;
import io.dropwizard.logging.async.AsyncLoggingEventAppenderFactory;
import io.dropwizard.logging.filter.LevelFilterFactory;
import io.dropwizard.logging.filter.NullLevelFilterFactory;
import io.dropwizard.logging.layout.LayoutFactory;
import io.dropwizard.request.logging.RequestLogFactory;
import java.util.TimeZone;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.server.*;
import org.slf4j.LoggerFactory;

/**
 * Custom request logger factory that will log detailed request information.
 *
 */
@Slf4j
public class MercuryRequestLoggerFactory implements RequestLogFactory {

    private final Logger logger = (Logger) LoggerFactory.getLogger(MercuryRequestLoggerFactory.class);

    @NotNull
    private final TimeZone timeZone = TimeZone.getTimeZone("UTC");

    @Valid
    @NotNull
    private final ImmutableList<AppenderFactory> appenders = ImmutableList.<AppenderFactory>of(
            new ConsoleAppenderFactory()
    );

    @Override
    public boolean isEnabled() {
        return !appenders.isEmpty();
    }

    @Override
    public RequestLog build(String name) {
        logger.setAdditive(false);
        final LoggerContext context = logger.getLoggerContext();
        final LevelFilterFactory<ILoggingEvent> levelFilterFactory = new NullLevelFilterFactory<>();
        final AsyncAppenderFactory<ILoggingEvent> asyncAppenderFactory = new AsyncLoggingEventAppenderFactory();
        final LayoutFactory<ILoggingEvent> layoutFactory = (LoggerContext loggerContext, TimeZone timeZoneUtc) -> new MercuryHttpRequestLogLayout(loggerContext);
        final AppenderAttachableImpl<ILoggingEvent> attachable
                = new AppenderAttachableImpl<>();
        this.appenders.forEach((AppenderFactory output) -> {
            attachable.addAppender(output.build(context, name, layoutFactory, levelFilterFactory, asyncAppenderFactory));
        });
        return new MercuryHttpRequestLog(attachable, timeZone);
    }
}
