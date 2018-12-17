package com.inttra.mercury.cfast.batch;

import com.codahale.metrics.health.HealthCheck;
import com.google.common.collect.Lists;
import com.google.inject.Module;
import com.inttra.atlantida.filestorage.S3ClientModule;
import com.inttra.atlantida.persistence.DynamoClientModule;
import com.inttra.atlantida.queue.SQSClientModule;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.cfast.batch.infrastructure.configs.CfastBatchApplicationConfig;
import com.inttra.mercury.cfast.batch.infrastructure.modules.CfastBatchBootstrapModule;
import com.inttra.mercury.cfast.batch.infrastructure.modules.QueuesModule;
import com.inttra.mercury.cfast.batch.infrastructure.modules.ReactorLaunchpadHook;
import io.dropwizard.Bundle;
import io.dropwizard.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Environment;

import javax.ws.rs.ext.ExceptionMapper;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiFunction;

public class CfastBatchApplication extends InttraServer<CfastBatchApplicationConfig> {

    public static void main(String[] args) throws Exception {
        new CfastBatchApplication().run(args);
    }

    public CfastBatchApplication() {
        super(getGuiceModules(),
                getModuleGenerators(),
                getResources(),
                getCommands(),
                getTasks(),
                getHealthCheckMap(),
                CfastBatchApplicationConfig.class,
                getExceptionMappers(),
                getBundles(),
                getPostSetupHooks());
    }

    private static List<PostSetupHook<CfastBatchApplicationConfig>> getPostSetupHooks() {
        return Lists.newArrayList(new ReactorLaunchpadHook());
    }

    private static List<Bundle> getBundles() {
        return Lists.newArrayList();
    }

    private static List<ExceptionMapper> getExceptionMappers() {
        return Lists.newArrayList();
    }

    private static HashMap<String, Class<? extends HealthCheck>> getHealthCheckMap() {
        return new HashMap<>();
    }

    private static List<Task> getTasks() {
        return Lists.newArrayList();
    }

    private static List<Command> getCommands() {
        return Lists.newArrayList();
    }

    private static List<BiFunction<? super CfastBatchApplicationConfig, Environment, Module>> getModuleGenerators() {
        return Collections.singletonList(CfastBatchBootstrapModule::new);
    }

    private static List<Module> getGuiceModules() {
        return Lists.newArrayList(
                new QueuesModule());
    }

    private static List<Class<?>> getResources() {
        return Lists.newArrayList();
    }
}
