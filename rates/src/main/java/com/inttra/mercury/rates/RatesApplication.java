package com.inttra.mercury.rates;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.rates.config.RatesConfig;
import com.inttra.mercury.rates.resources.RatesResource;
import io.dropwizard.Bundle;
import io.dropwizard.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Environment;

import javax.ws.rs.ext.ExceptionMapper;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiFunction;

import static java.util.Arrays.asList;

public class RatesApplication extends InttraServer<RatesConfig> {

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
                RatesConfig.class,
                getExceptionMappers(),
                getBundles(),
                getPostSetupHooks());
    }

    private static List<PostSetupHook<RatesConfig>> getPostSetupHooks() {
        return new ArrayList<>();
    }

    private static List<Bundle> getBundles() {
        return new ArrayList<>();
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
        return new ArrayList<>();
    }

    private static List<BiFunction<? super RatesConfig, Environment, Module>> getModuleGenerators() {
        return new ArrayList<>();
    }

    private static List<Module> getGuiceModules() {
        return new ArrayList<>();
    }

    private static List<Class<?>> getResources() {
        List<Class<?>> resourceList = new ArrayList<>();
        resourceList.add(RatesResource.class);
        return resourceList;
    }
}
