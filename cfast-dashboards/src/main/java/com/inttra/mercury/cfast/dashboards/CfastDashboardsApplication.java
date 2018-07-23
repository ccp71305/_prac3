package com.inttra.mercury.cfast.dashboards;

import com.inttra.mercury.InttraServer;
import com.inttra.mercury.cfast.dashboards.carrier.resource.CarrierDashboardResource;
import com.inttra.mercury.cfast.dashboards.commands.DynamoTableCommand;
import com.inttra.mercury.cfast.dashboards.config.CfastDashboardsApplicationModule;
import com.inttra.mercury.cfast.dashboards.config.CfastDashboardsConfig;
import com.inttra.mercury.cfast.dashboards.customer.resource.CustomerDashboardResource;
import com.inttra.mercury.cfast.dashboards.supply.resources.SupplyDashboardResource;
import com.inttra.mercury.cfast.dashboards.util.StaticSwaggerResource;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.bundles.redirect.PathRedirect;
import io.dropwizard.bundles.redirect.RedirectBundle;

import java.util.ArrayList;
import java.util.List;

public class CfastDashboardsApplication {

    public static void main(final String[] args) throws Exception {
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(CarrierDashboardResource.class);
        resourceList.add(CustomerDashboardResource.class);
        resourceList.add(SupplyDashboardResource.class);
        resourceList.add(StaticSwaggerResource.class);

        InttraServer<CfastDashboardsConfig> server = InttraServer.<CfastDashboardsConfig>builder()
                .moduleGenerator(CfastDashboardsApplicationModule::new)
                .configurationClass(CfastDashboardsConfig.class)
                .resources(resourceList)
                .command(new DynamoTableCommand())
                .bundle(new AssetsBundle("/META-INF/resources/webjars/swagger-ui/3.0.19", "/cam/dashboards/swagger", "index.html"))
                .bundle(new RedirectBundle(new PathRedirect("/cam/dashboards/swagger", "/cam/dashboards/swagger/index.html?url=/cam/dashboards/swagger.json")))
                .build();

        server.run(args);
    }
}
