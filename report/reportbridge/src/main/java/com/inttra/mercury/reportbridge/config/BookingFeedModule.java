package com.inttra.mercury.reportbridge.config;

import com.google.inject.AbstractModule;
import com.google.inject.name.Names;
import com.inttra.mercury.reportbridge.booking.BookingFeedProcessorTask;
import io.dropwizard.setup.Environment;
import io.dropwizard.util.Duration;

import java.util.Queue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.SynchronousQueue;
import java.util.concurrent.ThreadPoolExecutor;

public class BookingFeedModule extends AbstractModule {

    private FeedConfiguration bookingFeedConfiguration;
    private Environment environment;

    public BookingFeedModule(FeedConfiguration bookingFeedConfiguration, Environment environment) {
        this.bookingFeedConfiguration = bookingFeedConfiguration;
        this.environment = environment;
    }


    @Override
    protected void configure() {
        SynchronousQueue processorWorkQueue = new SynchronousQueue<>();
        ExecutorService processorExecutor = environment.lifecycle().executorService(BookingFeedProcessorTask.FEEDPROCESSOR_NAME)
                .minThreads(bookingFeedConfiguration.getMinimumThreadCount())
                .maxThreads(bookingFeedConfiguration.getMaximumThreadCount())
                .keepAliveTime(Duration.seconds(0))
                .workQueue(processorWorkQueue)
                .shutdownTime(Duration.seconds(30))
                .rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
                .build();
        bind(Queue.class).annotatedWith(Names.named(BookingFeedProcessorTask.FEEDPROCESSOR_NAME)).toInstance(processorWorkQueue);
        bind(ExecutorService.class).annotatedWith(Names.named(BookingFeedProcessorTask.FEEDPROCESSOR_NAME)).toInstance(processorExecutor);
        bind(FeedConfiguration.class).annotatedWith(Names.named("Booking")).toInstance(bookingFeedConfiguration);
    }
}
