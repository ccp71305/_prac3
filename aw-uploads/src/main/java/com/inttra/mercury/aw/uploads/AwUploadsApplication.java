package com.inttra.mercury.aw.uploads;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AwUploadsApplicationConfiguration;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.AwUploadsBootstrapModule;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.JerseySetupHook;
import com.inttra.mercury.aw.uploads.infrastructure.dropwizard.TableCreateCommand;
import com.inttra.mercury.aw.uploads.infrastructure.filestorage.FileStorageModule;
import com.inttra.mercury.aw.uploads.infrastructure.network.NetworkServicesModule;
import com.inttra.mercury.aw.uploads.infrastructure.persistence.PersistenceModule;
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
import java.util.HashMap;
import java.util.List;
import java.util.function.BiFunction;

import static com.google.common.collect.Lists.newArrayList;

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
        return newArrayList(new JerseySetupHook());
    }

    private static List<Bundle> getBundles() {
        return newArrayList(
                new AssetsBundle("/META-INF/resources/webjars/swagger-ui/3.0.19", "/uploads/swagger", "index.html"),
                new RedirectBundle(new PathRedirect("/uploads/swagger", "/uploads/swagger/index.html?url=/uploads/swagger.json"))
        );
    }

    private static List<ExceptionMapper> getExceptionMappers() {
        return newArrayList();
    }

    private static HashMap<String, Class<? extends HealthCheck>> getHealthCheckMap() {
        return new HashMap<>();
    }

    private static List<Task> getTasks() {
        return newArrayList();
    }

    private static List<Command> getCommands() {
        return newArrayList(new TableCreateCommand());
    }

    private static List<BiFunction<? super AwUploadsApplicationConfiguration, Environment, Module>> getModuleGenerators() {
        return newArrayList(AwUploadsBootstrapModule::new);
    }

    private static List<Module> getGuiceModules() {
        return newArrayList(
                new FileStorageModule(),
                new PersistenceModule(),
                new NetworkServicesModule()
        );
    }

    private static List<Class<?>> getResources() {
        return newArrayList(
                UploadResource.class,
                StatusResource.class,
                StaticSwaggerResource.class
        );
    }
}
