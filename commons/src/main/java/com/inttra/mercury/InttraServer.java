package com.inttra.mercury;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.authentication.AuthenticationFilter;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.database.AuroraDataSourceProvider;
import com.inttra.mercury.database.MyBatisConfigModule;
import com.inttra.mercury.exception.MercuryExceptionMapper;
import com.inttra.mercury.resources.InttraServerResource;
import io.dropwizard.Application;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.client.JerseyClientBuilder;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import org.eclipse.jetty.servlets.CrossOriginFilter;

import javax.servlet.DispatcherType;
import javax.servlet.FilterRegistration;
import javax.ws.rs.client.Client;
import java.util.*;

/**
 * Inttra Server
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InttraServer extends Application<ApplicationConfiguration> {

    private Injector injector = null;
    private Environment environment = null;

    protected List<Module> guiceModules = null;
    protected List<Class> resourceList = null;
    protected List<Task> taskList = null;
    protected HashMap<String, HealthCheck> healthCheckMap = null;
    protected List<Class<?>> myBatisMapperClasses = null;

    /**
     * Starts the instance of the service.
     *
     * @param configuration Unused.
     * @param environment   Operating environment in which the jersey web service is registered.
     * @throws Exception if something goes wrong.
     */
    public void run(
            ApplicationConfiguration configuration,
            Environment environment) throws Exception {

        this.environment = environment;

        configureDepencyInjection(configuration, environment);
        registerGuiceModules(guiceModules);
        registerJerseyClient();
        registerFilters();
        registerExceptions();
        registerResources(resourceList);
        registerHealthChecks(healthCheckMap);
        registerTasks(taskList);
        //TODO: Persistence Health Check
    }

    private void configureDepencyInjection(ApplicationConfiguration configuration, Environment environment) {
        if (guiceModules == null) {
            guiceModules = new ArrayList<>();
        }

        if (myBatisMapperClasses != null) {
            ApplicationConfiguration applicationConfiguration = configuration;
            MyBatisConfigModule myBatisConfigModule = new MyBatisConfigModule(myBatisMapperClasses, AuroraDataSourceProvider.getAuroraDataSourceProvider(environment, applicationConfiguration));
            guiceModules.add(myBatisConfigModule);
        }

        guiceModules.add(new ApplicationConfigurationInjector(configuration));
    }

    private void registerTasks(List<Task> taskList) {
        if (taskList != null) {
            for (Task task : taskList) {
                Task task1 = injector.getInstance(task.getClass());
                environment.admin().addTask(task1);
            }
        }
    }

    @Override
    public void initialize(final Bootstrap<ApplicationConfiguration> bootstrap) {
        bootstrap.addBundle(new AssetsBundle("/apidocs", "/inttra/mercury/apidocs", "index.html"));
    }

    private void registerJerseyClient() {
        environment.jersey().register(injector.getInstance(Client.class));
    }

    private void registerExceptions() {
        environment.jersey().register(new MercuryExceptionMapper());
    }

    private void registerGuiceModules(List<Module> guiceModules) {
        injector = Guice.createInjector(guiceModules);
    }

    private void registerHealthChecks(HashMap<String, HealthCheck> healthCheckMap) {
        if (healthCheckMap != null) {
            for (Map.Entry<String, HealthCheck> healthCheck : healthCheckMap.entrySet()) {
                environment.healthChecks().register(healthCheck.getKey(), healthCheck.getValue());
            }
        }
    }

    private void registerResources(List<Class> resourceList) {
        environment.jersey().register(injector.getInstance(InttraServerResource.class));
        if (resourceList != null) {
            for (Class resource : resourceList) {
                environment.jersey().register(injector.getInstance(resource));
            }
        }
    }

    private void registerFilters() {
        // Auth filter
        environment.jersey().register(injector.getInstance(AuthenticationFilter.class));

        // CrossOrigin filter
        FilterRegistration.Dynamic filter = environment.servlets().addFilter("CORSFilter", CrossOriginFilter.class);
        filter.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), false, environment.getApplicationContext().getContextPath() + "*");
        filter.setInitParameter("allowedOrigins", "*");
        filter.setInitParameter("allowedHeaders", "X-Requested-With,Content-Type,Accept,Origin");
        filter.setInitParameter("allowedMethods", "OPTIONS,GET,PUT,POST,DELETE,HEAD");
    }

    private class ApplicationConfigurationInjector extends AbstractModule {

        ApplicationConfiguration applicationConfiguration = null;

        public ApplicationConfigurationInjector(ApplicationConfiguration configuration) {
            this.applicationConfiguration = configuration;
        }

        @Override
        protected void configure() {
            bind(ApplicationConfiguration.class).toInstance(applicationConfiguration);
            Client client = new JerseyClientBuilder(environment).using(applicationConfiguration.getJerseyClientConfiguration()).build(getName());
            bind(Client.class).toInstance(client);
        }
    }

}
