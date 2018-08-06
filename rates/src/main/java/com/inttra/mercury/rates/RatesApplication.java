package com.inttra.mercury.rates;

import com.codahale.metrics.health.HealthCheck;
import com.fasterxml.jackson.jaxrs.xml.JacksonJaxbXMLProvider;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.infrastructure.dropwizard.RatesApplicationConfig;
import com.inttra.mercury.rates.infrastructure.external.NetworkServicesModule;
import com.inttra.mercury.rates.infrastructure.fxrates.FxRateModule;
import com.inttra.mercury.rates.infrastructure.repository.DynamoDbModule;
import com.inttra.mercury.rates.infrastructure.repository.DynamoTableCommand;
import com.inttra.mercury.rates.resources.StaticSwaggerResource;
import com.inttra.mercury.rates.infrastructure.xml.XmlMapperModule;
import com.inttra.mercury.rates.resources.FxRatesResource;
import com.inttra.mercury.rates.resources.RatesResource;
import com.inttra.mercury.rates.resources.XmlRatesInboundResource;
import io.dropwizard.Bundle;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.bundles.redirect.PathRedirect;
import io.dropwizard.bundles.redirect.RedirectBundle;
import io.dropwizard.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Environment;
import org.glassfish.jersey.media.multipart.MultiPartFeature;

import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.Arrays;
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
        return Arrays.asList((applicationConfig, environment, injector) -> {
            JacksonJaxbXMLProvider provider = injector.getInstance(JacksonJaxbXMLProvider.class);
            environment.jersey().register(provider);
            environment.jersey().getResourceConfig().register(MultiPartFeature.class);
        });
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

        return new ArrayList<>(asList(new DynamoTableCommand()));
    }

    private static List<BiFunction<? super RatesApplicationConfig, Environment, Module>> getModuleGenerators() {
        return new ArrayList<>(asList(DynamoDbModule::new));
    }

    private static List<Module> getGuiceModules() {
        List<Module> modules = new ArrayList<>();
        modules.add(new XmlMapperModule());
        modules.add(new FxRateModule());
        modules.add(new NetworkServicesModule());

        return modules;
    }

    private static List<Class<?>> getResources() {
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(RatesResource.class);
        resourceList.add(XmlRatesInboundResource.class);
        resourceList.add(FxRatesResource.class);
        resourceList.add(StaticSwaggerResource.class);
        return resourceList;
    }
}
