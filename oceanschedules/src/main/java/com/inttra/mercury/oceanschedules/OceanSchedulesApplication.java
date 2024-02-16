package com.inttra.mercury.oceanschedules;

import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.database.MyBatisConfigModule;
import com.inttra.mercury.database.MyCustomBatisModule;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.oceanschedules.config.DynamoTableCommand;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.controller.RequestExceptionMapper;
import com.inttra.mercury.oceanschedules.controller.SecurityExceptionMapper;
import com.inttra.mercury.oceanschedules.controller.ServiceExceptionMapper;
import com.inttra.mercury.oceanschedules.controller.UnrecognizedPropertyExceptionMapper;
import com.inttra.mercury.oceanschedules.module.OceanschedulesModule;
import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.ScheduleCutoffOffsetMapper;
import com.inttra.mercury.oceanschedules.persistence.portpair.PortPairMapper;
import com.inttra.mercury.oceanschedules.persistence.userData.UserDataMapper;
import com.inttra.mercury.oceanschedules.persistence.vesselDetails.ScheduleVesselDetailsMapper;
import com.inttra.mercury.oceanschedules.resources.CarrierResource;
import com.inttra.mercury.oceanschedules.resources.OSProcessResource;
import com.inttra.mercury.oceanschedules.resources.RecentSearchResource;
import com.inttra.mercury.oceanschedules.resources.ScheduleResource;
import com.inttra.mercury.oceanschedules.resources.SubscribedCarrierResource;
import com.inttra.mercury.oceanschedules.resources.UserPreferenceResource;
import com.inttra.mercury.oceanschedules.resources.VesselDetailsResource;
import io.dropwizard.core.setup.Environment;
import org.mybatis.guice.datasource.helper.JdbcHelper;

import jakarta.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.BiFunction;

/**
 * Represents a DropWizard web service that operates on {@link OceanSchedulesApplication} resources.
 */
public class OceanSchedulesApplication {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {

        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(ScheduleResource.class);
        resourceList.add(RecentSearchResource.class);
        resourceList.add(VesselDetailsResource.class);
        resourceList.add(UserPreferenceResource.class);
        resourceList.add(SubscribedCarrierResource.class);
        resourceList.add(CarrierResource.class);
        resourceList.add(OSProcessResource.class);

        List<Class<?>> myBatisMapperClasses = Arrays.asList(
                DatabaseHealthCheckMapper.class,
                UserDataMapper.class,
                ScheduleVesselDetailsMapper.class,
                ScheduleCutoffOffsetMapper.class,
                PortPairMapper.class
        );

        List<ExceptionMapper> exceptionMappers = Arrays.asList(new RequestExceptionMapper(),
                new ServiceExceptionMapper(),
                new SecurityExceptionMapper(),
                new UnrecognizedPropertyExceptionMapper());

        InttraServer<OceanSchedulesConfig> server = InttraServer.<OceanSchedulesConfig>builder()
                .moduleGenerator(OceanschedulesModule::new)
                .configurationClass(OceanSchedulesConfig.class)
                .command(new DynamoTableCommand())
                .resources(resourceList)
                .moduleGenerator((c, e) -> MyCustomBatisModule.builder()
                        .name("mySql-oceanschedules")
                        .jdbcHelper(JdbcHelper.MySQL)
                        .dataSourceFactory(c.getDatabase())
                        .environment(e)
                        .mybatisMapperClasses(myBatisMapperClasses)
                        .build())
                .exceptionMappers(exceptionMappers)
                .build();

        server.run(args);
    }

    private static List<BiFunction<? super OceanSchedulesConfig, Environment, Module>> getModuleGenerators(List<Class<?>> myBatisMapperClasses) {
        List<BiFunction<? super OceanSchedulesConfig, Environment, Module>> moduleGenerators = new ArrayList<>();
        moduleGenerators.add((c, e) -> (new MyBatisConfigModule<>(c, e, myBatisMapperClasses)));
        moduleGenerators.add((c, e) -> (new OceanschedulesModule(c, e)));
        return moduleGenerators;
    }

}
