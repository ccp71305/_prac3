package com.inttra.mercury.cfast.dashboards;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cfast.dashboards.carrier.resource.CarrierDashboardResource;
import com.inttra.mercury.cfast.dashboards.commands.DynamoTableCommand;
import com.inttra.mercury.cfast.dashboards.config.CfastDashboardsApplicationModule;
import com.inttra.mercury.cfast.dashboards.config.CfastDashboardsConfig;
import com.inttra.mercury.cfast.dashboards.customer.resource.CustomerDashboardResource;

import java.util.ArrayList;
import java.util.List;

public class CfastDashboardsApplication {

    public static void main(final String[] args) throws Exception {
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(CarrierDashboardResource.class);
        resourceList.add(CustomerDashboardResource.class);

        InttraServer<CfastDashboardsConfig> server = InttraServer.<CfastDashboardsConfig>builder()
                .moduleGenerator(CfastDashboardsApplicationModule::new)
                .configurationClass(CfastDashboardsConfig.class)
                .resources(resourceList)
                .command(new DynamoTableCommand())
                .build();

        server.run(args);
    }
}
