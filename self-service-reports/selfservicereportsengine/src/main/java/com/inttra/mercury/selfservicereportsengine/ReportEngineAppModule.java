package com.inttra.mercury.selfservicereportsengine;

import com.inttra.mercury.cloudsdk.storage.api.StorageClient;
import com.inttra.mercury.cloudsdk.storage.factory.StorageClientFactory;
import com.google.inject.AbstractModule;
import com.google.inject.multibindings.MapBinder;
import com.google.inject.name.Names;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.email.module.EmailSenderConfig;
import com.inttra.mercury.email.service.EmailTemplatesLoader;
import com.inttra.mercury.excel.temp.InttraTempFileCreationStrategy;
import com.inttra.mercury.selfservicereportsengine.engine.common.Constants;
import com.inttra.mercury.selfservicereportsengine.engine.common.SelfServiceReportConfig;
import com.inttra.mercury.selfservicereportsengine.engine.services.Report;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.SiDetailReport;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.AutoBookingReminderReport;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.BookingContainerStatusReport;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.BookingDetailReport;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailDao;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.BookingDetailRSDao;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.DetentionAndDemurrageReport;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailReportDao;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.SiDetailIWHDao;
import io.dropwizard.core.setup.Environment;
import io.dropwizard.util.Duration;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.TempFile;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ThreadPoolExecutor;

import static com.inttra.mercury.selfservicereportsengine.engine.common.Constants.REVISION_BATCH_SIZE;
import static org.apache.poi.util.DefaultTempFileCreationStrategy.POIFILES;

@Slf4j
public class ReportEngineAppModule extends AbstractModule {

    private static final String REPORT_PROCESSOR = "ReportProcessor";

    private SelfServiceReportConfig config;
    private Environment environment;

    private final List<String> emailTemplateList = Arrays.asList("SiDetailCustomerEmailTemplate.json","SiDetailCarrierEmailTemplate.json","AutoBookingReminderEmailTemplate.json",
            "DetentionDemurrageNotificationEmailTemplate.json","GeneralNotificationEmailTemplate.json");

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

        // Bind ReportNames to Report class.
        MapBinder<String, Report> reportMapBinder = MapBinder.newMapBinder(binder(), String.class, Report.class);

        // Booking Details
        reportMapBinder.addBinding(Constants.REPORT_BK_DETAIL).to(BookingDetailReport.class);
        reportMapBinder.addBinding(Constants.REPORT_CARRIER_BK_DETAIL).to(BookingDetailReport.class);

        // Booking Container Status
        reportMapBinder.addBinding(Constants.REPORT_BK_CONTAINER_STATUS).to(BookingContainerStatusReport.class);
        reportMapBinder.addBinding(Constants.REPORT_CARRIER_BK_CONTAINER_STATUS).to(BookingContainerStatusReport.class);

        //AUTO BK REMINDER
        reportMapBinder.addBinding(Constants.REPORT_AUTO_BK_REMINDER).to(AutoBookingReminderReport.class);
        reportMapBinder.addBinding(Constants.REPORT_DETENTION_DEMURRAGE).to(DetentionAndDemurrageReport.class);

        //SI Detail Report
        reportMapBinder.addBinding(Constants.REPORT_SI_DETAIL).to(SiDetailReport.class);
        reportMapBinder.addBinding(Constants.REPORT_CARRIER_SI_DETAIL).to(SiDetailReport.class);


        bind(Integer.class).annotatedWith(Names.named(REVISION_BATCH_SIZE)).toInstance(config.getProcessorConfiguration().getNumberOfRecordsPerBatch());
        bind(BookingDetailDao.class).to(BookingDetailRSDao.class); // Set data source to RedShift

        bind(SiDetailReportDao.class).to(SiDetailIWHDao.class);//setting data source to IWH
        // Apache POI SXSSFWorkbook - Temp file settings.
        TempFile.setTempFileCreationStrategy(new InttraTempFileCreationStrategy(new File(config.getTempFileStorageLocation(), POIFILES)));

        bind(EmailSenderConfig.class).toInstance(config.getEmailSenderConfig());
        bind(EmailTemplatesLoader.class).toInstance(new EmailTemplatesLoader(emailTemplateList));

        //black list email service definitions is bound here
        bindNetworkServices(config.getServiceDefinitions());
        
        StorageClient s3StorageClient = StorageClientFactory.createDefaultS3Client();
        log.info("S3 Storage Client created");
        log.info("S3StorageClient: {}", s3StorageClient);
        bind(StorageClient.class).toInstance(s3StorageClient);
        
    }

    protected void bindNetworkServices(List<ServiceDefinition> networkServices) {
        if (networkServices != null) {
            networkServices
                    .forEach(sd -> bind(ServiceDefinition.class)
                            .annotatedWith(Names.named(sd.getName()))
                            .toInstance(sd));
        }
    }
}