package com.inttra.mercury.rates.api;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.DynamoTableCommand;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.JerseySetupHook;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesApplicationConfig;
import com.inttra.mercury.rates.api.infrastructure.dropwizard.RatesBootstrapModule;
import com.inttra.mercury.rates.api.infrastructure.eventbus.EventBusLaunchpadHook;
import com.inttra.mercury.rates.api.infrastructure.eventbus.EventBusModule;
import com.inttra.mercury.rates.api.infrastructure.fxrates.FxRateModule;
import com.inttra.mercury.rates.api.infrastructure.persistence.PersistenceModule;
import com.inttra.mercury.rates.api.resources.AddonSearchResource;
import com.inttra.mercury.rates.api.resources.AddonsResource;
import com.inttra.mercury.rates.api.resources.FxRatesResource;
import com.inttra.mercury.rates.api.resources.RateSearchHistoryResource;
import com.inttra.mercury.rates.api.resources.RateSearchResource;
import com.inttra.mercury.rates.api.resources.RatesFileIngestionResource;
import com.inttra.mercury.rates.api.resources.RatesJsonIngestionResource;
import com.inttra.mercury.rates.api.resources.RatesXmlIngestionResource;
import com.inttra.mercury.rates.api.resources.StaticSwaggerResource;
import com.inttra.mercury.rates.commons.application.aliasing.AliasModule;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbModule;
import com.inttra.mercury.rates.commons.infrastructure.tenancy.TenancyContextModule;
import com.inttra.mercury.rates.commons.infrastructure.xml.XmlMapperModule;
import io.dropwizard.Bundle;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.bundles.redirect.PathRedirect;
import io.dropwizard.bundles.redirect.RedirectBundle;
import io.dropwizard.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Bootstrap;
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

    @Override
    protected void setupConfigurationFactoryFactory(Bootstrap<RatesApplicationConfig> bootstrap) {
        // we want to keep the default ConfigurationFactoryFactory such that ConfigOverride prefixes work
    }

    private static List<PostSetupHook<RatesApplicationConfig>> getPostSetupHooks() {
        return asList(new JerseySetupHook(), new EventBusLaunchpadHook());
    }

    private static List<Bundle> getBundles() {
        return asList(
                new AssetsBundle("/META-INF/resources/webjars/swagger-ui/3.0.19", "/rates/swagger", "index.html"),
                new RedirectBundle(new PathRedirect("/rates/swagger", "/rates/swagger/index.html?url=/rates/swagger.json"))
        );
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
        modules.add(new AliasModule());
        modules.add(new XmlMapperModule());
        modules.add(new FxRateModule());
        modules.add(new TenancyContextModule());
        modules.add(new PersistenceModule());
        modules.add(new EventBusModule());
        return modules;
    }

    private static List<Class<?>> getResources() {
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(RatesFileIngestionResource.class);
        resourceList.add(RatesJsonIngestionResource.class);
        resourceList.add(RatesXmlIngestionResource.class);
        resourceList.add(FxRatesResource.class);
        resourceList.add(RateSearchResource.class);
        resourceList.add(RateSearchHistoryResource.class);
        resourceList.add(AddonSearchResource.class);
        resourceList.add(StaticSwaggerResource.class);
        resourceList.add(AddonsResource.class);
        return resourceList;
    }
}
