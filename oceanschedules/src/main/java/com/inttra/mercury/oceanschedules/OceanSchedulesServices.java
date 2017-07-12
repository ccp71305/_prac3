package com.inttra.mercury.oceanschedules;

import com.codahale.metrics.health.HealthCheck;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.health.AppHealthCheck;
import com.inttra.mercury.health.DatabaseHealthCheck;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.controller.OceanSchedulesExceptionMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.UserDataMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleVesselDetailsMapper;
import com.inttra.mercury.oceanschedules.resources.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/**
 * Represents a DropWizard web service that operates on
 * {@link OceanSchedulesServices} resources.
 */
public class OceanSchedulesServices {

    /**
     * Main entry point to the service application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {

        List<Class> resourceList = new ArrayList<>();
        resourceList.add(ScheduleResource.class);
        resourceList.add(RecentSearchResource.class);
        resourceList.add(VesselDetailsResource.class);
        resourceList.add(UserPreferenceResource.class);
        resourceList.add(TestCarrierResource.class);

        List<Class<?>> myBatisMapperClasses = Arrays.asList(
              DatabaseHealthCheckMapper.class,
                UserDataMapper.class,
                ScheduleVesselDetailsMapper.class
        );

        HashMap<String, Class<? extends HealthCheck>> healthCheckMap = new HashMap<>();
        healthCheckMap.put("Basic functionality", AppHealthCheck.class);
        healthCheckMap.put("Database Health Check", DatabaseHealthCheck.class);

        InttraServer<OceanSchedulesConfig> server = InttraServer.<OceanSchedulesConfig>builder()
                .configClass(OceanSchedulesConfig.class)
                .resourceList(resourceList)
                .healthCheckMap(healthCheckMap)
                .myBatisMapperClasses(myBatisMapperClasses)
                .exceptionMapper(new OceanSchedulesExceptionMapper())
                .build();

        server.run(args);
    }

}
