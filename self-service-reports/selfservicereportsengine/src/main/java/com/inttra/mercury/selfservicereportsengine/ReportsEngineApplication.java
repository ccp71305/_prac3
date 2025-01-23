package com.inttra.mercury.selfservicereportsengine;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.email.module.EmailSenderModule;
import com.inttra.mercury.selfservicereportsengine.engine.common.FontsModule;
import com.inttra.mercury.selfservicereportsengine.engine.common.OracleDBListener;
import com.inttra.mercury.selfservicereportsengine.engine.common.SelfServiceReportConfig;
import com.inttra.mercury.selfservicereportsengine.engine.common.TempFilesPurgeProcessor;
import com.inttra.mercury.selfservicereportsengine.engine.listener.ListenerManager;
import com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.ReportMapper;
import com.inttra.mercury.selfservicereportsengine.engine.resources.SelfServiceEngineAdminResource;
//import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.redshift.SIMapper;
import com.inttra.mercury.selfservicereportsengine.reports.sidetail.persistance.mapper.oracle.SIDetailIWHMapper;
import com.inttra.mercury.selfservicereportsengine.reports.autobookingreminder.persistance.mapper.AutoBookingReminderDetailsMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingcontainerstatus.persistance.mapper.BookingContainerStatusMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.BookingDetailIWHMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.oracle.GeographyMapper;
import com.inttra.mercury.selfservicereportsengine.reports.bookingdetail.persistance.mapper.redshift.BookingDetailRSMapper;
import com.inttra.mercury.selfservicereportsengine.reports.detentionanddemurrage.persistance.mapper.DetentionAndDemurrageMapper;
import io.dropwizard.core.setup.Environment;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.Arrays;
import java.util.List;

public class ReportsEngineApplication {

    public static void main(String[] args) throws Exception {

        List<Class<?>> inttraDBMapperClasses = Arrays.asList(ReportMapper.class,
                GeographyMapper.class,
                com.inttra.mercury.selfservicereportsengine.engine.persistence.mapper.GeographyMapper.class);
        List<Class<?>> iwhDBMapperClasses = Arrays.asList(BookingDetailIWHMapper.class,SIDetailIWHMapper.class);
        List<Class<?>> redShiftDBMapperClasses = Arrays.asList(BookingDetailRSMapper.class,
                BookingContainerStatusMapper.class,AutoBookingReminderDetailsMapper.class,
                DetentionAndDemurrageMapper.class);
        List<Class<?>> selfServiceReportResources = Arrays.asList(SelfServiceEngineAdminResource.class);


        InttraServer<SelfServiceReportConfig> server = InttraServer.<SelfServiceReportConfig>builder()
                .configurationClass(SelfServiceReportConfig.class)
                .resources(selfServiceReportResources)
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-inttradb")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getInttraDatabase())
                        .environment(e)
                        .mybatisMapperClasses(inttraDBMapperClasses)
                        .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("oracle-iwh_db")
                        .jdbcHelper(JdbcHelper.Oracle_Service)
                        .dataSourceFactory(c.getIwhDatabase())
                        .environment(e)
                        .mybatisMapperClasses(iwhDBMapperClasses)
                        .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("redshift-db")
                        .jdbcHelper(JdbcHelper.PostgreSQL)
                        .dataSourceFactory(c.getRedshiftDatabase())
                        .mybatisMapperClasses(redShiftDBMapperClasses)
                        .environment(e)
                        .build())
                .moduleGenerator((c, e) -> new ReportEngineAppModule(c, e))
                .moduleGenerator((c, e) -> new FontsModule())
                .moduleGenerator((c, e) -> new EmailSenderModule(c.getEmailSenderConfig(), e))
                .postSetupHook(ReportsEngineApplication::startListener)
                .build();
        server.run(args);
    }

    private static void startListener(SelfServiceReportConfig config, Environment env, Injector injector)
            throws Exception {
        final ListenerManager oracleDBListener = new ListenerManager(injector.getInstance(OracleDBListener.class), config.getProcessorConfiguration().getReportRequestPollingIntervalInSeconds());
        env.lifecycle().manage(oracleDBListener);

        final ListenerManager purgeProcessor = new ListenerManager(injector.getInstance(TempFilesPurgeProcessor.class), config.getProcessorConfiguration().getDeleteFileProcessIntervalInSeconds());
        env.lifecycle().manage(purgeProcessor);
    }
}
