package com.inttra.mercury.selfservicereportsengine;

import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.google.inject.AbstractModule;
import com.google.inject.multibindings.MapBinder;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import com.inttra.mercury.listener.Listener;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.common.OracleDBListener;
import com.inttra.mercury.selfservicereportsengine.engine.common.SelfServiceReportConfig;
import com.inttra.mercury.selfservicereportsengine.engine.reports.bookingdetail.BookingDetailReport;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import io.dropwizard.setup.Environment;
import io.dropwizard.util.Duration;

import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.TEMPLATE_S3_BUCKET;

public class ReportEngineAppModule extends AbstractModule {

    private static final String REPORT_PROCESSOR = "ReportProcessor";

    private SelfServiceReportConfig config;
    private Environment environment;

    public ReportEngineAppModule(SelfServiceReportConfig config, Environment environment) {
        this.config = config;
        this.environment = environment;
    }

    @Override
    protected void configure() {

        ArrayBlockingQueue outboundWorkQueue = new ArrayBlockingQueue<>(config.getProcessorConfiguration().getProcessingQueueSize());
        bind(Queue.class).annotatedWith(Names.named(REPORT_PROCESSOR)).toInstance(outboundWorkQueue);
        ExecutorService processExecutor = environment.lifecycle().executorService(REPORT_PROCESSOR)
                .minThreads(config.getProcessorConfiguration().getNumberOfThreadsMin())
                .maxThreads(config.getProcessorConfiguration().getNumberOfThreadsMax())
                .keepAliveTime(Duration.seconds(0))
                .workQueue(outboundWorkQueue)
                .shutdownTime(Duration.seconds(30))
                .rejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy())
                .build();
        bind(ThreadPoolExecutor.class).annotatedWith(Names.named(REPORT_PROCESSOR)).toInstance((ThreadPoolExecutor)processExecutor);
        bind(Listener.class).to(OracleDBListener.class);

        MapBinder<String, Report> reportMapBinder = MapBinder.newMapBinder(binder(), String.class, Report.class);
        reportMapBinder.addBinding(Constants.REPORT_BK_DETAIL).to(BookingDetailReport.class);

        AmazonS3 s3 = AmazonS3ClientBuilder.defaultClient();
        bind(AmazonS3.class).toInstance(s3);
        bind(String.class).annotatedWith(Names.named(TEMPLATE_S3_BUCKET)).toInstance(config.getTemplateBucketName());
    }
}