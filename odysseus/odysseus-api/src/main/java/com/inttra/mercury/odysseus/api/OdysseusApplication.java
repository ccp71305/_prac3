package com.inttra.mercury.odysseus.api;

import com.codahale.metrics.health.HealthCheck;
import com.google.common.collect.Lists;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.odysseus.api.resources.StaticSwaggerResource;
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

public class OdysseusApplication extends InttraServer<OdysseusApplicationConfig> {

        public static void main(String[] args) throws Exception {
            new OdysseusApplication().run(args);
        }

        public OdysseusApplication() {
            super(getGuiceModules(),
                    getModuleGenerators(),
                    getResources(),
                    getCommands(),
                    getTasks(),
                    getHealthCheckMap(),
                    OdysseusApplicationConfig.class,
                    getExceptionMappers(),
                    getBundles(),
                    getPostSetupHooks());
        }

        private static List<PostSetupHook<OdysseusApplicationConfig>> getPostSetupHooks() {
            return Lists.newArrayList();
        }

        private static List<Bundle> getBundles() {
            return asList(
                    new AssetsBundle("/META-INF/resources/webjars/swagger-ui/3.0.19", "/ais/swagger", "index.html"),
                    new RedirectBundle(new PathRedirect("/ais/swagger", "/ais/swagger/index.html?url=/ais/swagger.json"))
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
            return Lists.newArrayList();
        }

        private static List<BiFunction<? super OdysseusApplicationConfig, Environment, Module>> getModuleGenerators() {
            return new ArrayList<>(Collections.singletonList(OdysseusBootstrapModule::new));
        }

        private static List<Module> getGuiceModules() {
            return Lists.newArrayList();
        }

        private static List<Class<?>> getResources() {
            List<Class<?>> resourceList = new ArrayList<>();
            resourceList.add(StaticSwaggerResource.class);
            return resourceList;
        }
    }
