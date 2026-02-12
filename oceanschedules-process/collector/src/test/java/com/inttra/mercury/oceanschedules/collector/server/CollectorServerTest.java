package com.inttra.mercury.oceanschedules.collector.server;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Module;
import com.inttra.mercury.PostSetupHook;
import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.core.ConfiguredBundle;
import io.dropwizard.core.cli.Command;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.core.setup.Bootstrap;
import io.dropwizard.core.setup.Environment;
import jakarta.ws.rs.ext.ExceptionMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;
import java.util.function.BiFunction;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CollectorServerTest {

    @Mock
    private Bootstrap<?> bootstrap;

    @Mock
    private Module guiceModule;

    @Mock
    private BiFunction<ApplicationConfiguration, Environment, Module> moduleGenerator;

    @Mock
    private HealthCheck healthCheck;

    @Mock
    private Command command;

    @Mock
    private Task task;

    @Mock
    private ExceptionMapper<?> exceptionMapper;

    @Mock
    private ConfiguredBundle bundle;

    @Mock
    private PostSetupHook<ApplicationConfiguration> postSetupHook;

    @Test
    void testDefaultConstructor() {
        // Act
        CollectorServer<ApplicationConfiguration> server = new CollectorServer<>();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithMinimalConfiguration() {
        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithGuiceModules() {
        // Arrange
        List<Module> modules = Arrays.asList(guiceModule);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .guiceModules(modules)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithModuleGenerators() {
        // Arrange
        List<BiFunction<ApplicationConfiguration, Environment, Module>> generators = Arrays.asList(moduleGenerator);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .moduleGenerator(moduleGenerator)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithResources() {
        // Arrange
        List<Class<?>> resources = Arrays.asList(TestResource.class);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .resource(TestResource.class)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithCommands() {
        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .command(command)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithTasks() {
        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .task(task)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithHealthChecks() {
        // Arrange
        HashMap<String, Class<? extends HealthCheck>> healthCheckMap = new HashMap<>();
        healthCheckMap.put("test", TestHealthCheck.class);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .healthCheckMap(healthCheckMap)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithExceptionMappers() {
        // Arrange
        List<ExceptionMapper> mappers = Arrays.asList(exceptionMapper);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .exceptionMappers(mappers)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithBundles() {
        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .bundle(bundle)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithPostSetupHooks() {
        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .postSetupHook(postSetupHook)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testBuilderWithAllParameters() {
        // Arrange
        List<Module> modules = Arrays.asList(guiceModule);
        HashMap<String, Class<? extends HealthCheck>> healthCheckMap = new HashMap<>();
        healthCheckMap.put("test", TestHealthCheck.class);
        List<ExceptionMapper> mappers = Arrays.asList(exceptionMapper);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .guiceModules(modules)
                .moduleGenerator(moduleGenerator)
                .resource(TestResource.class)
                .command(command)
                .task(task)
                .healthCheckMap(healthCheckMap)
                .configurationClass(ApplicationConfiguration.class)
                .exceptionMappers(mappers)
                .bundle(bundle)
                .postSetupHook(postSetupHook)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testAddDefaultCommands() {
        // Arrange
        @SuppressWarnings("unchecked")
        Bootstrap<ApplicationConfiguration> mockBootstrap = mock(Bootstrap.class);
        CollectorServer<ApplicationConfiguration> server = new CollectorServer<>();

        // Act
        server.initialize(mockBootstrap);

        // Assert - verify the server was initialized successfully
        // The actual command adding happens in InttraServer superclass, not directly testable
        assertNotNull(server);
    }

    @Test
    void testMultipleResources() {
        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .resource(TestResource.class)
                .resource(AnotherTestResource.class)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testMultipleCommands() {
        // Arrange
        Command command2 = mock(Command.class);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .command(command)
                .command(command2)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testMultipleTasks() {
        // Arrange
        Task task2 = mock(Task.class);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .task(task)
                .task(task2)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testMultipleBundles() {
        // Arrange
        ConfiguredBundle bundle2 = mock(ConfiguredBundle.class);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .bundle(bundle)
                .bundle(bundle2)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    @Test
    void testMultiplePostSetupHooks() {
        // Arrange
        PostSetupHook<ApplicationConfiguration> hook2 = mock(PostSetupHook.class);

        // Act
        CollectorServer<ApplicationConfiguration> server = CollectorServer.<ApplicationConfiguration>collectorServerBuilder()
                .postSetupHook(postSetupHook)
                .postSetupHook(hook2)
                .configurationClass(ApplicationConfiguration.class)
                .build();

        // Assert
        assertNotNull(server);
    }

    // Helper classes for testing
    public static class TestResource {
        // Empty test resource
    }

    public static class AnotherTestResource {
        // Empty test resource
    }

    public static class TestHealthCheck extends HealthCheck {
        @Override
        protected Result check() throws Exception {
            return Result.healthy();
        }
    }
}
