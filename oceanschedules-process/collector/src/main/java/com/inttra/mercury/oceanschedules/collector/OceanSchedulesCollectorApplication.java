package com.inttra.mercury.oceanschedules.collector;

import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.oceanschedules.collector.server.CollectorServer;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorConfig;
import com.inttra.mercury.oceanschedules.collector.config.OceanSchedulesCollectorModule;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairMapper;
import com.inttra.mercury.oceanschedules.collector.persistence.PortPairReadOnlyMapper;
import com.inttra.mercury.oceanschedules.collector.service.ScheduleCollectorJob;
import com.inttra.mercury.oceanschedules.collector.service.ScheduleCollectorProcessor;
import io.dropwizard.core.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Represents a DropWizard web service that operates on {@link OceanSchedulesCollectorApplication} resources.
 */
@Slf4j
public class OceanSchedulesCollectorApplication {

    private static List<BiFunction<? super OceanSchedulesCollectorConfig, Environment, Module>> getModuleGenerators() {
        List<BiFunction<? super OceanSchedulesCollectorConfig, Environment, Module>> moduleGenerators = new ArrayList<>();
        moduleGenerators.add((c, e) -> (new OceanSchedulesCollectorModule(c, e)));
        return moduleGenerators;
    }

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {
        log.info("Starting OS Collector application ...");

        List<Class<?>> myBatisMapperClasses = new ArrayList<>(Arrays.asList(
                DatabaseHealthCheckMapper.class,
                PortPairMapper.class
        ));
        List<Class<?>> myBatisMapperReadOnlyClasses = new ArrayList<>(Arrays.asList(
                PortPairReadOnlyMapper.class
        ));

        CollectorServer server = CollectorServer.<OceanSchedulesCollectorConfig>collectorServerBuilder()
                .configurationClass(OceanSchedulesCollectorConfig.class)
                .moduleGenerators(getModuleGenerators())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mySql-PortPair")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getDataSourceFactory())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMapperClasses)
                        .build())
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mySql-PortPair-readonly")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getReadOnlyDatabase())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMapperReadOnlyClasses)
                        .build()).postSetupHook(OceanSchedulesCollectorApplication::startCollectorProcess)
                .build();
        server.run(args);
    }

    private static void startCollectorProcess(OceanSchedulesCollectorConfig oceanSchedulesCollectorConfig, Environment environment, Injector injector) {

        ScheduleCollectorJob collectorJob = injector.getInstance(ScheduleCollectorJob.class);
        collectorJob.start();
    }


}
