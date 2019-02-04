package com.inttra.mercury.cam;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.cam.allocation.resources.AllocationResource;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeExceptionsResource;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeLoadResource;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeResource;
import com.inttra.mercury.cam.bookingnotice.resources.BookingNoticeSearchResource;
import com.inttra.mercury.cam.clientconfig.ClientConfigurationResource;
import com.inttra.mercury.cam.config.ContainerAllocationApplicationModule;
import com.inttra.mercury.cam.config.ContainerAllocationConfig;
import com.inttra.mercury.cam.config.ddbmigrations.DynamoTableCommand;
import com.inttra.mercury.cam.config.elasticsearch.ElasticSearchCommand;
import com.inttra.mercury.cam.contract.resources.ContractImportResource;
import com.inttra.mercury.cam.contract.resources.ContractResource;
import com.inttra.mercury.cam.core.StaticSwaggerResource;
import com.inttra.mercury.cam.customer.CustomerResource;
import com.inttra.mercury.cam.dashboards.supply.SupplyDashboardExpansionResource;
import com.inttra.mercury.cam.forecast.resources.ForecastResource;
import com.inttra.mercury.cam.supply.resources.SupplyBestMatchResource;
import com.inttra.mercury.cam.supply.resources.SupplyManualSearchResource;
import com.inttra.mercury.cam.supply.resources.SupplyResource;
import io.dropwizard.Bundle;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.bundles.redirect.PathRedirect;
import io.dropwizard.bundles.redirect.RedirectBundle;
import io.dropwizard.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Environment;

import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiFunction;

import static java.util.Arrays.asList;

public class ContainerAllocationApplication extends InttraServer<ContainerAllocationConfig> {
    public static void main(String[] args) throws Exception {
        new ContainerAllocationApplication().run(args);
    }

    public ContainerAllocationApplication() {
        super(getGuiceModules(),
                getModuleGenerators(),
                getResources(),
                getCommands(),
                getTasks(),
                getHealthCheckMap(),
                ContainerAllocationConfig.class,
                getExceptionMappers(),
                getBundles(),
                getPostSetupHooks());
    }

    private static List<PostSetupHook<ContainerAllocationConfig>> getPostSetupHooks() {
        return new ArrayList<>();
    }

    private static List<Bundle> getBundles() {
        AssetsBundle assetsBundle = new AssetsBundle("/META-INF/resources/webjars/swagger-ui/3.0.19", "/cam/swagger", "index.html");
        RedirectBundle redirectBundle = new RedirectBundle(new PathRedirect("/cam/swagger", "/cam/swagger/index.html?url=/cam/swagger.json"));
        return Arrays.asList(assetsBundle, redirectBundle);
    }

    private static List<ExceptionMapper> getExceptionMappers() {
        return new ArrayList<>();
    }

    private static HashMap<String, Class<? extends HealthCheck>> getHealthCheckMap() {
        return new HashMap<>();
    }

    private static List<Task> getTasks() {
        return new ArrayList<>();
    }

    private static List<Command> getCommands() {
        return new ArrayList<>(asList(new DynamoTableCommand(), new ElasticSearchCommand()));
    }

    private static List<BiFunction<? super ContainerAllocationConfig, Environment, Module>> getModuleGenerators() {
        return new ArrayList<>(asList(ContainerAllocationApplicationModule::new));
    }

    private static List<Module> getGuiceModules() {
        return new ArrayList<>();
    }

    private static List<Class<?>> getResources() {
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(ContractResource.class);
        resourceList.add(ContractImportResource.class);
        resourceList.add(ForecastResource.class);
        resourceList.add(SupplyResource.class);
        resourceList.add(SupplyBestMatchResource.class);
        resourceList.add(SupplyManualSearchResource.class);
        resourceList.add(SupplyDashboardExpansionResource.class);
        resourceList.add(BookingNoticeResource.class);
        resourceList.add(BookingNoticeLoadResource.class);
        resourceList.add(BookingNoticeSearchResource.class);
        resourceList.add(BookingNoticeExceptionsResource.class);
        resourceList.add(ClientConfigurationResource.class);
        resourceList.add(AllocationResource.class);
        resourceList.add(CustomerResource.class);
        resourceList.add(StaticSwaggerResource.class);
        return resourceList;
    }
}
