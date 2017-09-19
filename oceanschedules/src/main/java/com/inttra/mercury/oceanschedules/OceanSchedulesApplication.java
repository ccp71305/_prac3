package com.inttra.mercury.oceanschedules;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.database.MyBatisConfigModule;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.controller.OceanSchedulesExceptionMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleCutoffOffsetMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.ScheduleVesselDetailsMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.UserDataMapper;
import com.inttra.mercury.oceanschedules.resources.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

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
        resourceList.add(TestCarrierResource.class);
        resourceList.add(SubscribedCarrierResource.class);
        resourceList.add(ProgressiveRenderTestResource.class);

        List<Class<?>> myBatisMapperClasses = new ArrayList<>(Arrays.asList(
                UserDataMapper.class,
                ScheduleVesselDetailsMapper.class,
                ScheduleCutoffOffsetMapper.class
        ));

        InttraServer<OceanSchedulesConfig> server = InttraServer.<OceanSchedulesConfig>builder()
                .configurationClass(OceanSchedulesConfig.class)
                .resources(resourceList)
                .moduleGenerator(
                        (c, e) -> (new MyBatisConfigModule<OceanSchedulesConfig>(c, e, myBatisMapperClasses))
                )
                .exceptionMapper(new OceanSchedulesExceptionMapper())
                .build();

        server.run(args);
    }

}
