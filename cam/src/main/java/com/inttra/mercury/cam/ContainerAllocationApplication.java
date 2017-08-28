package com.inttra.mercury.cam;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.resources.ContractResource;

import java.util.ArrayList;
import java.util.List;

public class ContainerAllocationApplication {

    /**
     * Main entry point to the Container Allocation Management Application.
     *
     * @param args program argument, passed along as-is to the service.
     * @throws Exception if something goes wrong.
     */
    public static void main(final String[] args) throws Exception {

        // Bring your own Resources!
        List<Class> resourceList = new ArrayList();
        resourceList.add(ContractResource.class);


        /** List<Class<?>> myBatisMapperClasses = new ArrayList<>(Arrays.asList(
        ));**/

        InttraServer<ContainerAllocationConfig> server = InttraServer.<ContainerAllocationConfig>builder()
                .configurationClass(ContainerAllocationConfig.class)
                .resourceList(resourceList)
                .build();

        server.run(args);
    }

}
