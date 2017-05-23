package com.inttra.mercury.oceanschedules;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.config.OceanSchedulesConfig;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.RecentSearchMapper;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.UserPreferenceMapper;
import com.inttra.mercury.oceanschedules.resources.RecentSearchResource;
import com.inttra.mercury.oceanschedules.resources.ScheduleResource;
import com.inttra.mercury.oceanschedules.resources.UserPreferenceResource;
import com.inttra.mercury.oceanschedules.resources.VesselDetailsResource;

import java.util.ArrayList;
import java.util.Arrays;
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

        List<Class<?>> myBatisMapperClasses = Arrays.asList(
                RecentSearchMapper.class,
                UserPreferenceMapper.class
        );

        InttraServer<OceanSchedulesConfig> server = InttraServer.<OceanSchedulesConfig>builder()
                .configClass(OceanSchedulesConfig.class)
                .resourceList(resourceList)
                .myBatisMapperClasses(myBatisMapperClasses)
                .build();

        server.run(args);
    }

}
