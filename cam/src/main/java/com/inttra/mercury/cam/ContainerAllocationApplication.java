package com.inttra.mercury.cam;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cam.config.ContainerAllocationApplicationInjector;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.DynamoTableComand;
import com.inttra.mercury.cam.contract.resources.ContractResource;
import com.inttra.mercury.cam.contract.resources.ContractResourceOld;
import com.inttra.mercury.cam.forecast.resources.ForecastResource;
import com.inttra.mercury.cam.forecast.resources.ForecastResourceOld;
import com.inttra.mercury.cam.supply.resources.SupplyResource;
import com.inttra.mercury.cam.supply.resources.SupplyResourceOld;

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
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(ContractResourceOld.class);
        resourceList.add(ContractResource.class);
        resourceList.add(ForecastResourceOld.class);
        resourceList.add(ForecastResource.class);
        resourceList.add(SupplyResourceOld.class);
        resourceList.add(SupplyResource.class);

        InttraServer<ContainerAllocationConfig> server = InttraServer.<ContainerAllocationConfig>builder()
                .moduleGenerator(ContainerAllocationApplicationInjector::generator)
                .command(new DynamoTableComand())
                .configurationClass(ContainerAllocationConfig.class)
                .resources(resourceList)
                .build();

        server.run(args);
    }
}
