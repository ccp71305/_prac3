package com.inttra.mercury.oceanschedules.collector.server;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.ConfigProcessingServerCommand;
import io.dropwizard.core.ConfiguredBundle;
import io.dropwizard.core.cli.CheckCommand;
import io.dropwizard.core.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import lombok.Builder;
import lombok.Singular;

import jakarta.ws.rs.ext.ExceptionMapper;
import java.util.HashMap;
import java.util.List;
import java.util.function.BiFunction;

public class CollectorServer<T extends ApplicationConfiguration> extends InttraServer {


    public CollectorServer() {
        super();
    }

    @Builder(builderMethodName = "collectorServerBuilder")
    public CollectorServer(List<Module> guiceModules,
                           @Singular List<BiFunction<? super T, Environment, Module>> moduleGenerators,
                           @Singular List<Class<?>> resources,
                           @Singular List<Command> commands,
                           @Singular List<Task> tasks,
                           HashMap<String, Class<? extends HealthCheck>> healthCheckMap,
                           Class<T> configurationClass,
                           List<ExceptionMapper> exceptionMappers,
                           @Singular List<ConfiguredBundle> bundles,
                           @Singular List<PostSetupHook<T>> postSetupHooks) {
        super(guiceModules,moduleGenerators,resources,commands,tasks,healthCheckMap,configurationClass,exceptionMappers,bundles,postSetupHooks);
    }

    @Override
    protected void addDefaultCommands(Bootstrap bootstrap) {
        bootstrap.addCommand(new CollectorServerCommand<>(this));
        bootstrap.addCommand(new CheckCommand<>(this));

    }



}
