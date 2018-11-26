package com.inttra.mercury.aw.uploads;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AwUploadsApplicationConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AwUploadsBootstrapModule;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.JerseySetupHook;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageModule;
import com.inttra.mercury.aw.uploads.resources.StaticSwaggerResource;
import com.inttra.mercury.aw.uploads.resources.StatusResource;
import com.inttra.mercury.aw.uploads.resources.UploadResource;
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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiFunction;

import static java.util.Arrays.asList;

public final class AwUploadsApplication extends InttraServer<AwUploadsApplicationConfiguration> {
    public static void main(String[] args) throws Exception {
        new AwUploadsApplication().run(args);
    }

    public AwUploadsApplication() {
        super(getGuiceModules(),
                getModuleGenerators(),
                getResources(),
                getCommands(),
                getTasks(),
                getHealthCheckMap(),
                AwUploadsApplicationConfiguration.class,
                getExceptionMappers(),
                getBundles(),
                getPostSetupHooks());
    }

    private static List<PostSetupHook<AwUploadsApplicationConfiguration>> getPostSetupHooks() {
        return new ArrayList<>(Collections.singletonList(new JerseySetupHook()));
    }

    private static List<Bundle> getBundles() {
        return asList(
                new AssetsBundle("/META-INF/resources/webjars/swagger-ui/3.0.19", "/uploads/swagger", "index.html"),
                new RedirectBundle(new PathRedirect("/uploads/swagger", "/uploads/swagger/index.html?url=/uploads/swagger.json"))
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
        return new ArrayList<>();
    }

    private static List<BiFunction<? super AwUploadsApplicationConfiguration, Environment, Module>> getModuleGenerators() {
        return new ArrayList<>(Collections.singletonList(AwUploadsBootstrapModule::new));
    }

    private static List<Module> getGuiceModules() {
        return new ArrayList<>(Arrays.asList(
                new FileStorageModule()
        ));
    }

    private static List<Class<?>> getResources() {
        return new ArrayList<>(Arrays.asList(
                UploadResource.class,
                StatusResource.class,
                StaticSwaggerResource.class
        ));
    }
}
