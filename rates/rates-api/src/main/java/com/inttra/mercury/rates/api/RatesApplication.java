package com.inttra.mercury.rates.api;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.api.infrastructure.aliases.AliasModule;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.JerseySetupHook;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesApplicationConfig;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesBootstrapModule;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.ReactorLaunchpadHook;
import com.inttra.mercury.rates.api.infrastructure.external.NetworkServicesModule;
import com.inttra.mercury.rates.api.infrastructure.filestorage.FileStorageModule;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRateModule;
import com.inttra.mercury.rates.api.infrastructure.queue.QueuesModule;
import com.inttra.mercury.rates.api.infrastructure.repository.DynamoDbModule;
import com.inttra.mercury.rates.api.infrastructure.repository.DynamoTableCommand;
import com.inttra.mercury.rates.api.infrastructure.tenancy.TenancyContextModule;
import com.inttra.mercury.rates.api.infrastructure.xml.XmlMapperModule;
import com.inttra.mercury.rates.api.resources.FxRatesResource;
import com.inttra.mercury.rates.api.resources.RateSearchResource;
import com.inttra.mercury.rates.api.resources.RatesFileIngestionResource;
import com.inttra.mercury.rates.api.resources.RatesJsonIngestionResource;
import com.inttra.mercury.rates.api.resources.RatesXmlIngestionResource;
import com.inttra.mercury.rates.api.resources.StaticSwaggerResource;
import io.dropwizard.Bundle;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.bundles.redirect.PathRedirect;
import io.dropwizard.bundles.redirect.RedirectBundle;
import io.dropwizard.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Environment;

import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiFunction;

import static java.util.Arrays.asList;

public class RatesApplication extends InttraServer<RatesApplicationConfig> {

    public static void main(String[] args) throws Exception {
        new RatesApplication().run(args);
    }

    public RatesApplication() {
        super(getGuiceModules(),
                getModuleGenerators(),
                getResources(),
                getCommands(),
                getTasks(),
                getHealthCheckMap(),
                RatesApplicationConfig.class,
                getExceptionMappers(),
                getBundles(),
                getPostSetupHooks());
    }

    private static List<PostSetupHook<RatesApplicationConfig>> getPostSetupHooks() {
        return asList(new JerseySetupHook(), new ReactorLaunchpadHook());
    }

    private static List<Bundle> getBundles() {
        return new ArrayList<Bundle>() {{
            add(new AssetsBundle("/META-INF/resources/webjars/swagger-ui/3.0.19", "/rates/swagger", "index.html"));
            add(new RedirectBundle(new PathRedirect("/rates/swagger", "/rates/swagger/index.html?url=/rates/swagger.json")));
        }};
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
        return new ArrayList<>(Collections.singletonList(new DynamoTableCommand()));
    }

    private static List<BiFunction<? super RatesApplicationConfig, Environment, Module>> getModuleGenerators() {
        return new ArrayList<>(Collections.singletonList(RatesBootstrapModule::new));
    }

    private static List<Module> getGuiceModules() {
        List<Module> modules = new ArrayList<>();
        modules.add(new DynamoDbModule());
        modules.add(new XmlMapperModule());
        modules.add(new FxRateModule());
        modules.add(new AliasModule());
        modules.add(new NetworkServicesModule());
        modules.add(new TenancyContextModule());
        modules.add(new QueuesModule());
        modules.add(new FileStorageModule());

        return modules;
    }

    private static List<Class<?>> getResources() {
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(RatesFileIngestionResource.class);
        resourceList.add(RatesJsonIngestionResource.class);
        resourceList.add(RatesXmlIngestionResource.class);
        resourceList.add(FxRatesResource.class);
        resourceList.add(RateSearchResource.class);
        resourceList.add(StaticSwaggerResource.class);
        return resourceList;
    }
}
