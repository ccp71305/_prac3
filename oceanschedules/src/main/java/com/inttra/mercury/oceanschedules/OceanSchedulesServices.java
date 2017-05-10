package com.inttra.mercury.oceanschedules;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.resources.OceanSchedulesResource;

import java.util.ArrayList;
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
        resourceList.add(OceanSchedulesResource.class);

        InttraServer.build(new ArrayList<>(), resourceList, new ArrayList<>(), new HashMap<>(), new ArrayList<>()).run(args);
    }

}
