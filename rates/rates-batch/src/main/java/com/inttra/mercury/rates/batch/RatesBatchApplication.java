package com.inttra.mercury.rates.batch;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.batch.infrastructure.appianway.AppianWayIntegrationModule;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.DynamoDummyWriterLaunchpadHook;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchBootstrapModule;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.ReactorLaunchpadHook;
import com.inttra.mercury.rates.batch.infrastructure.filestorage.FileStorageModule;
import com.inttra.mercury.rates.batch.infrastructure.queue.QueuesModule;
import com.inttra.mercury.rates.commons.infrastructure.aliases.AliasModule;
import com.inttra.mercury.rates.commons.infrastructure.external.NetworkServicesModule;
import com.inttra.mercury.rates.commons.infrastructure.repository.DynamoDbModule;
import com.inttra.mercury.rates.commons.infrastructure.tenancy.TenancyContextModule;
import com.inttra.mercury.rates.commons.infrastructure.xml.XmlMapperModule;
import io.dropwizard.Bundle;
import io.dropwizard.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Environment;

import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiFunction;

public class RatesBatchApplication extends InttraServer<RatesBatchApplicationConfig> {

    public static void main(String[] args) throws Exception {
        new RatesBatchApplication().run(args);
    }

    public RatesBatchApplication() {
        super(getGuiceModules(),
                getModuleGenerators(),
                getResources(),
                getCommands(),
                getTasks(),
                getHealthCheckMap(),
                RatesBatchApplicationConfig.class,
                getExceptionMappers(),
                getBundles(),
                getPostSetupHooks());
    }

    private static List<PostSetupHook<RatesBatchApplicationConfig>> getPostSetupHooks() {
        return Arrays.asList(
                new ReactorLaunchpadHook(),
                new DynamoDummyWriterLaunchpadHook()
        );
    }

    private static List<Bundle> getBundles() {
        return Collections.emptyList();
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
        return Collections.emptyList();
    }

    private static List<BiFunction<? super RatesBatchApplicationConfig, Environment, Module>> getModuleGenerators() {
        return Collections.singletonList(RatesBatchBootstrapModule::new);
    }

    private static List<Module> getGuiceModules() {
        List<Module> modules = new ArrayList<>();
        modules.add(new DynamoDbModule());
        modules.add(new AliasModule());
        modules.add(new NetworkServicesModule());
        modules.add(new TenancyContextModule());
        modules.add(new QueuesModule());
        modules.add(new FileStorageModule());
        modules.add(new XmlMapperModule());
        modules.add(new AppianWayIntegrationModule());
        return modules;
    }

    private static List<Class<?>> getResources() {
        return Collections.emptyList();
    }
}
