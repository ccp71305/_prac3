package com.inttra.mercury;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.codahale.metrics.health.HealthCheck;
import com.google.common.base.Supplier;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.auth.AuthenticationFilter;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.ConfigProcessingServerCommand;
import com.inttra.mercury.config.ConfigurationFunction;
import com.inttra.mercury.config.CustomConfigurationFactoryFactory;
import com.inttra.mercury.config.DatabaseAppConfig;
import com.inttra.mercury.config.ElasticSearchServiceConfig;
import com.inttra.mercury.database.AuroraDataSourceProvider;
import com.inttra.mercury.database.MyBatisConfigModule;
import com.inttra.mercury.database.mapper.aurora.DatabaseHealthCheckMapper;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import com.inttra.mercury.filters.CORSCustomFilter;
import com.inttra.mercury.filters.JerseyClientRequestLoggingFilter;
import com.inttra.mercury.filters.MercuryRequestLoggingFilter;
import com.inttra.mercury.health.AppHealthCheck;
import com.inttra.mercury.health.DatabaseHealthCheck;
import com.inttra.mercury.resources.InttraServerResource;
import io.dropwizard.Application;
import io.dropwizard.assets.AssetsBundle;
import io.dropwizard.cli.CheckCommand;
import io.dropwizard.cli.Command;
import io.dropwizard.client.JerseyClientBuilder;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import io.searchbox.client.JestClient;
import lombok.Builder;
import lombok.Singular;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.servlets.DoSFilter;
import org.glassfish.jersey.server.filter.RolesAllowedDynamicFeature;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import javax.ws.rs.client.Client;
import javax.ws.rs.ext.ExceptionMapper;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Inttra Server
 */
@Slf4j
public class InttraServer<T extends ApplicationConfiguration> extends Application<T> {

    public static final String HEALTH_CHECK_BASIC_FUNCTIONALITY = "Basic functionality";
    public static final String DATABASE_HEALTH_CHECK = "Database Health Check";

    private Injector injector;
    private Environment environment;

    private List<Module> guiceModules;
    private List<ConfigurationFunction<T, Module>> moduleGenerators;
    private List<Class> resources;
    private List<Command> commands;
    private List<Task> tasks;
    private HashMap<String, Class<? extends HealthCheck>> healthCheckMap;
    private List<Class<?>> myBatisMapperClasses;
    private Class<T> configurationClass;
    private ExceptionMapper exceptionMapper;

    /**
     * Hack for Testing, Dropwizard Apprule requires a default constructor boo!
     */
    public InttraServer() {
        super();
    }

    @Builder
    public InttraServer(@Singular List<Module> guiceModules,
                        @Singular List<ConfigurationFunction<T, Module>> moduleGenerators,
                        @Singular List<Class> resources,
                        @Singular List<Command> commands,
                        @Singular List<Task> tasks,
                        HashMap<String, Class<? extends HealthCheck>> healthCheckMap,
                        @Singular List<Class<?>> myBatisMapperClasses,
                        Class<T> configurationClass,
                        ExceptionMapper exceptionMapper) {
        this.guiceModules = guiceModules;
        this.moduleGenerators = moduleGenerators;
        this.resources = resources;
        this.commands = commands;
        this.tasks = tasks;
        this.healthCheckMap = healthCheckMap;
        this.myBatisMapperClasses = myBatisMapperClasses;
        this.configurationClass = configurationClass;
        this.exceptionMapper = exceptionMapper;
    }

    @Override
    public void initialize(Bootstrap<T> bootstrap) {
        bootstrap.setConfigurationFactoryFactory(new CustomConfigurationFactoryFactory<>(configurationClass));
        bootstrap.addBundle(new AssetsBundle("/auth/login", "/auth/login", "login.html"));
        super.initialize(bootstrap);
    }

    @Override
    protected void addDefaultCommands(Bootstrap<T> bootstrap) {
        bootstrap.addCommand(new ConfigProcessingServerCommand<>(this));
        bootstrap.addCommand(new CheckCommand<>(this));
        if (commands != null) {
            commands.forEach(bootstrap::addCommand);
        }
    }

    /**
     * Starts the instance of the service.
     *
     * @param configuration Unused.
     * @param environment   Operating environment in which the jersey web service is registered.
     * @throws Exception if something goes wrong.
     */
    @Override
    public void run(T configuration, Environment environment) throws Exception {
        InttraServer.this.environment = environment;

        // These calls have to be first, for any method following that depends on Guice
        // TODO make this less brittle.
        configureDependencyInjection(configuration, environment);
        registerGuiceModules(guiceModules);
        configureSecurity(environment);
        registerJerseyClient();
        registerFilters();
        registerExceptions();
        registerResources(resources);
        registerHealthChecks(healthCheckMap);
        registerTasks(tasks);
    }

    private void configureDependencyInjection(T configuration, Environment environment) {
        if (guiceModules == null) {
            guiceModules = new ArrayList<>();
        }

        for (ConfigurationFunction<T, Module> moduleFunction : moduleGenerators) {
            Module m = moduleFunction.apply(configuration);
            guiceModules.add(m);
        }

        if (configuration instanceof DatabaseAppConfig) {
            if (myBatisMapperClasses != null) {
                myBatisMapperClasses.add(DatabaseHealthCheckMapper.class);
                if (null == healthCheckMap) {
                    healthCheckMap = new HashMap<>();
                }

                healthCheckMap.put(DATABASE_HEALTH_CHECK, DatabaseHealthCheck.class);

                MyBatisConfigModule myBatisConfigModule = new MyBatisConfigModule(
                        myBatisMapperClasses,
                        AuroraDataSourceProvider.getAuroraDataSourceProvider(environment,
                                ((DatabaseAppConfig) configuration).getDataSourceFactory()));
                guiceModules.add(myBatisConfigModule);
            }
        }

        guiceModules.add(new ApplicationConfigurationInjector(configuration, configurationClass));
    }

    private void registerGuiceModules(List<Module> guiceModules) {
        injector = Guice.createInjector(guiceModules);
    }

    private void configureSecurity(Environment environment) {
        // Jetty defaults to 200KB Post Size w/ 1000 Keys max:
        // http://www.eclipse.org/jetty/documentation/9.4.x/configuring-form-size.html

        // DoS filter
        // http://www.eclipse.org/jetty/documentation/9.4.x/dos-filter.html
        environment.servlets().addFilter("DoSFilter", DoSFilter.class);

        // Auth filter
        environment.jersey().register(injector.getInstance(AuthenticationFilter.class));
        environment.jersey().register(RolesAllowedDynamicFeature.class);
    }

    private void registerJerseyClient() {
        environment.jersey().register(injector.getInstance(Client.class));
    }

    private void registerFilters() {
        environment.jersey().register(CORSCustomFilter.class);
        if (log.isDebugEnabled()) {
            environment.jersey().register(MercuryRequestLoggingFilter.class);
        }
    }

    private void registerExceptions() {
        if (exceptionMapper != null) {
            environment.jersey().register(exceptionMapper);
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

    private void registerHealthChecks(HashMap<String, Class<? extends HealthCheck>> healthCheckMap) {
        if (null == healthCheckMap) {
            healthCheckMap = new HashMap<>();
        }

        healthCheckMap.put(HEALTH_CHECK_BASIC_FUNCTIONALITY, AppHealthCheck.class);

        for (Map.Entry<String, Class<? extends HealthCheck>> healthCheck : healthCheckMap.entrySet()) {
            environment.healthChecks().register(healthCheck.getKey(), injector.getInstance(
                    healthCheck.getValue()));
        }
    }

    private void registerTasks(List<Task> taskList) {
        if (taskList != null) {
            for (Task task : taskList) {
                Task task1 = injector.getInstance(task.getClass());
                environment.admin().addTask(task1);
            }
        }
    }

    private class ApplicationConfigurationInjector<T extends ApplicationConfiguration> extends AbstractModule {

        T applicationConfiguration = null;
        Class<T> clazz = null;

        public ApplicationConfigurationInjector(T configuration, Class<T> clazz) {
            this.applicationConfiguration = configuration;
            this.clazz = clazz;
        }

        @Override
        protected void configure() {
            //Needed for Server (commons) components that need to work at the base class level.
            bind(ApplicationConfiguration.class).toInstance(applicationConfiguration);
            bind(clazz).toInstance(applicationConfiguration);

            // Jersey client setup.
            Client client = new JerseyClientBuilder(environment).using(applicationConfiguration.
                    getJerseyClientConfiguration()).build(getName());
            client.register(JerseyClientRequestLoggingFilter.class);
            bind(Client.class).toInstance(client);

            if (applicationConfiguration instanceof ElasticSearchServiceConfig) {
                configureJestClient((ElasticSearchServiceConfig) applicationConfiguration);
            }
        }

        protected void configureJestClient(ElasticSearchServiceConfig config) {
            final Supplier<LocalDateTime> clock = () -> LocalDateTime.now(ZoneOffset.UTC);
            AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
            final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider, config.getRegion(),
                    config.getService(), clock);
            final AWSSigningRequestInterceptor requestInterceptor =
                    new AWSSigningRequestInterceptor(awsSigner);
            bind(JestClient.class).toInstance(new JestClientBuilder(requestInterceptor, config.
                    getEndpointUrl()).getJestClient());
        }
    }

}
