package com.inttra.mercury.reportbridge;

import com.google.inject.Injector;
import com.google.inject.Key;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.reportbridge.booking.BookingFeedProcessorTask;
import com.inttra.mercury.reportbridge.booking.persistence.BookingFeedDao;
import com.inttra.mercury.reportbridge.booking.persistence.mapper.BookingFeedInttraMapper;
import com.inttra.mercury.reportbridge.booking.persistence.mapper.BookingFeedNonInttraMapper;
import com.inttra.mercury.reportbridge.booking.resources.BookingFeedResource;
import com.inttra.mercury.reportbridge.common.FeedProcessorTask;
import com.inttra.mercury.reportbridge.common.listener.SQSListener;
import com.inttra.mercury.reportbridge.common.listener.support.ListenerManager;
import com.inttra.mercury.reportbridge.common.messaging.SQSClient;
import com.inttra.mercury.reportbridge.config.BookingFeedModule;
import com.inttra.mercury.reportbridge.config.ReportBridgeApplicationInjector;
import com.inttra.mercury.reportbridge.config.ReportBridgeConfig;
import com.inttra.mercury.reportbridge.config.SQSConfiguration;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.Arrays;
import java.util.List;

@Slf4j
public class ReportBridgeApplication {

    private static final List<Class<?>> resourceClasses = Arrays.asList(BookingFeedResource.class);

    private static final List<Class<?>> inttraDBMapperClasses = Arrays.asList(BookingFeedInttraMapper.class, BookingFeedNonInttraMapper.class);

    private static final List<Class<?>> transactionalClasses = Arrays.asList(BookingFeedDao.class);


    public static void main(String[] args) throws Exception {
        InttraServer<ReportBridgeConfig> inttraServer = newServer();
        inttraServer.run(args);
    }


    private static InttraServer<ReportBridgeConfig> newServer() {
        return InttraServer.<ReportBridgeConfig>builder()
                .configurationClass(ReportBridgeConfig.class)
                .resources(resourceClasses)
                .moduleGenerator(ReportBridgeApplicationInjector::newInstance)
                .moduleGenerator((c ,e ) -> new BookingFeedModule(c.getBookingFeedConfiguration(), e))
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-inttra-rpt")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getInttraDatabase())
                        .environment(e)
                        .mybatisMapperClasses(inttraDBMapperClasses)
                        .transactionalServiceClasses(transactionalClasses)
                        .build())
                .postSetupHook(ReportBridgeApplication::startBookingFeedListener)
                .build();
    }

    private static void startBookingFeedListener(ReportBridgeConfig reportBridgeConfig, Environment env, Injector injector) throws Exception {
        if(reportBridgeConfig.getBookingFeedConfiguration().isEnabled()) {
            FeedProcessorTask feedProcessorTask = injector.getInstance(Key.get(BookingFeedProcessorTask.class));
            startListner(feedProcessorTask, reportBridgeConfig.getBookingFeedConfiguration().getSqsConfiguration(), env, injector);
        }
    }

    private static void startListner(final FeedProcessorTask feedProcessorTask, final SQSConfiguration sqsConfiguration, Environment env, Injector injector) throws Exception {
        SQSClient sqsClient = injector.getInstance(SQSClient.class);
        SQSListener sqsListener = new SQSListener(sqsClient, sqsConfiguration.getWaitTimeInSeconds(),
                sqsConfiguration.getMaxNumberOfMessages(), sqsConfiguration.getQueueUrl(),
                feedProcessorTask::process);
        ListenerManager listenerManager = new ListenerManager(sqsListener);
        env.lifecycle().manage(listenerManager);
        listenerManager.start();
    }
}
