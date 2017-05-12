package com.inttra.mercury.oceanschedules;

import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.config.MercuryOceanSchedulesAppInjector;
import com.inttra.mercury.oceanschedules.persistence.mapper.aurora.RecentSearchMapper;
import com.inttra.mercury.oceanschedules.resources.MonitorResource;
import com.inttra.mercury.oceanschedules.resources.RecentSearchResource;
import com.inttra.mercury.oceanschedules.resources.ScheduleResource;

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
        resourceList.add(MonitorResource.class);
        resourceList.add(ScheduleResource.class);
        resourceList.add(RecentSearchResource.class);

        List<Module> guiceModules = new ArrayList<>();
        guiceModules.add(new MercuryOceanSchedulesAppInjector());

        List<Class<?>> myBatisMapperClasses = Arrays.asList(
                RecentSearchMapper.class
        );
        InttraServer.builder()
                .guiceModules(guiceModules)
                .resourceList(resourceList)
                .myBatisMapperClasses(myBatisMapperClasses)
                .build()
                .run(args);
    }

}
