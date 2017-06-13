package com.inttra.mercury;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.DefaultAWSCredentialsProviderChain;
import com.codahale.metrics.health.HealthCheck;
import com.google.common.base.Supplier;
import com.google.inject.AbstractModule;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.authentication.AuthenticationFilter;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.inttra.mercury.config.CustomConfigurationFactoryFactory;
import com.inttra.mercury.config.TxTrackingESConfiguration;
import com.inttra.mercury.database.AuroraDataSourceProvider;
import com.inttra.mercury.database.MyBatisConfigModule;
import com.inttra.mercury.elasticsearch.JestClientBuilder;
import com.inttra.mercury.exception.MercuryExceptionMapper;
import com.inttra.mercury.resources.InttraServerResource;
import io.dropwizard.Application;
import io.dropwizard.client.JerseyClientBuilder;
import io.dropwizard.servlets.tasks.Task;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import io.searchbox.client.JestClient;
import lombok.Builder;
import org.eclipse.jetty.servlets.CrossOriginFilter;
import org.glassfish.jersey.server.filter.RolesAllowedDynamicFeature;
import vc.inreach.aws.request.AWSSigner;
import vc.inreach.aws.request.AWSSigningRequestInterceptor;

import javax.servlet.DispatcherType;
import javax.servlet.FilterRegistration;
import javax.ws.rs.client.Client;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

import static org.eclipse.jetty.servlets.CrossOriginFilter.*;

/**
 * Inttra Server
 */
public class InttraServer<T extends ApplicationConfiguration> extends Application<T> {

    private Injector injector = null;
    private Environment environment = null;
    private Class<T> configurationClass = null;
    protected List<Module> guiceModules = null;
    protected List<Class> resourceList = null;
    protected List<Task> taskList = null;
    protected HashMap<String, HealthCheck> healthCheckMap = null;
    protected List<Class<?>> myBatisMapperClasses = null;


    /**
     * Hack for Testing, Dropwizard Apprule requires a default constructor boo!
     */
    public InttraServer() {
        super();
    }

    @Builder
    public InttraServer(List<Module> guiceModules, List<Class> resourceList, List<Task> taskList, HashMap<String,
            HealthCheck> healthCheckMap, List<Class<?>> myBatisMapperClasses, Class configClass) {
        this.guiceModules = guiceModules;
        this.resourceList = resourceList;
        this.taskList = taskList;
        this.healthCheckMap = healthCheckMap;
        this.myBatisMapperClasses = myBatisMapperClasses;
        this.configurationClass = configClass;
    }

    private void configureDependencyInjection(T configuration, Environment environment) {
        if (guiceModules == null) {
            guiceModules = new ArrayList<>();
        }

        if (myBatisMapperClasses != null) {
            MyBatisConfigModule myBatisConfigModule = new MyBatisConfigModule(myBatisMapperClasses,
                    AuroraDataSourceProvider.getAuroraDataSourceProvider(environment, configuration.getDataSourceFactory()));
            guiceModules.add(myBatisConfigModule);
        }

        guiceModules.add(new ApplicationConfigurationInjector(configuration, configurationClass));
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
        registerResources(resourceList);
        registerHealthChecks(healthCheckMap);
        registerTasks(taskList);
        //TODO: Persistence Health Check
    }

    @Override
    public void initialize(Bootstrap<T> bootstrap) {
        bootstrap.setConfigurationFactoryFactory(new CustomConfigurationFactoryFactory(configurationClass));
        super.initialize(bootstrap);
    }

    private void configureSecurity(Environment environment) {
        // Auth filter
        environment.jersey().register(injector.getInstance(AuthenticationFilter.class));
        environment.jersey().register(RolesAllowedDynamicFeature.class);
    }

    private void registerTasks(List<Task> taskList) {
        if (taskList != null) {
            for (Task task : taskList) {
                Task task1 = injector.getInstance(task.getClass());
                environment.admin().addTask(task1);
            }
        }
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

        // CrossOrigin filter
        FilterRegistration.Dynamic filter = environment.servlets().addFilter("CORSFilter", CrossOriginFilter.class);
        filter.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), false, environment.getApplicationContext().getContextPath() + "*");
        filter.setInitParameter(ALLOWED_ORIGINS_PARAM, "*");
        filter.setInitParameter(ALLOWED_HEADERS_PARAM, "X-Requested-With,Content-Type,Accept,Origin");
        filter.setInitParameter(ALLOWED_METHODS_PARAM, "OPTIONS,GET,PUT,POST,DELETE,HEAD");
        filter.setInitParameter(EXPOSED_HEADERS_PARAM, "Link");
        filter.setInitParameter(ALLOW_CREDENTIALS_PARAM, "true");

        // Add URL mapping
        filter.addMappingForUrlPatterns(EnumSet.allOf(DispatcherType.class), true, "/*");

        // DO NOT pass a pre-flight request to down-stream auth filters
        // unauthenticated pre-flight requests should be permitted by spec
        filter.setInitParameter(CrossOriginFilter.CHAIN_PREFLIGHT_PARAM, Boolean.FALSE.toString());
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
            Client client = new JerseyClientBuilder(environment).using(applicationConfiguration.getJerseyClientConfiguration()).build(getName());
            bind(Client.class).toInstance(client);
            configureJestClient(applicationConfiguration.getTxTrackingElasticSearch());
        }

        protected void configureJestClient(TxTrackingESConfiguration config){
            final Supplier<LocalDateTime> clock = () -> LocalDateTime.now(ZoneOffset.UTC);
            AWSCredentialsProvider awsCredentialsProvider = new DefaultAWSCredentialsProviderChain();
            final AWSSigner awsSigner = new AWSSigner(awsCredentialsProvider, config.getRegion(), config.getService()  , clock);
            final AWSSigningRequestInterceptor requestInterceptor = new AWSSigningRequestInterceptor(awsSigner);
            bind(JestClient.class).toInstance(new JestClientBuilder(requestInterceptor, config.getEndpointUrl()).getJestClient());
        }

    }

}
