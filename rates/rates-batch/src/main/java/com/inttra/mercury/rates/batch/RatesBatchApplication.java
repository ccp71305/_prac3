package com.inttra.mercury.rates.batch;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.batch.infrastructure.dropwizard.RatesBatchApplicationConfig;
import io.dropwizard.Bundle;
import io.dropwizard.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Environment;

import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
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
        return Collections.emptyList();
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
        return Collections.emptyList();
    }

    private static List<Module> getGuiceModules() {
        List<Module> modules = new ArrayList<>();
        return modules;
    }

    private static List<Class<?>> getResources() {
        List<Class<?>> resourceList = new ArrayList<>();
        return resourceList;
    }
}
