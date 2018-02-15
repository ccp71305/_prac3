package com.inttra.mercury.cam;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cam.allocation.resources.AllocationResource;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeLoadResource;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeResource;
import com.inttra.mercury.cam.clientconfig.ClientConfigurationResource;
import com.inttra.mercury.cam.config.ContainerAllocationApplicationModule;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.ddbmigrations.DynamoTableCommand;
import com.inttra.mercury.cam.config.elasticsearch.ElasticSearchCommand;
import com.inttra.mercury.cam.contract.resources.ContractImportResource;
import com.inttra.mercury.cam.contract.resources.ContractResource;
import com.inttra.mercury.cam.customer.CustomerResource;
import com.inttra.mercury.cam.forecast.resources.ForecastResource;
import com.inttra.mercury.cam.supply.resources.SupplyBestMatchResource;
import com.inttra.mercury.cam.supply.resources.SupplyManualSearchResource;
import com.inttra.mercury.cam.supply.resources.SupplyResource;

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
        resourceList.add(ContractResource.class);
        resourceList.add(ContractImportResource.class);
        resourceList.add(ForecastResource.class);
        resourceList.add(SupplyResource.class);
        resourceList.add(SupplyBestMatchResource.class);
        resourceList.add(SupplyManualSearchResource.class);
        resourceList.add(BookingNoticeResource.class);
        resourceList.add(BookingNoticeLoadResource.class);
        resourceList.add(ClientConfigurationResource.class);
        resourceList.add(AllocationResource.class);
        resourceList.add(CustomerResource.class);

        InttraServer<ContainerAllocationConfig> server = InttraServer.<ContainerAllocationConfig>builder()
                .moduleGenerator(ContainerAllocationApplicationModule::new)
                .command(new DynamoTableCommand())
                .command(new ElasticSearchCommand())
                .configurationClass(ContainerAllocationConfig.class)
                .resources(resourceList)
                .build();

        server.run(args);
    }
}
