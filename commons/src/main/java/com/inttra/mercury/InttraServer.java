package com.inttra.mercury;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.config.DataSourceConfiguration;
import com.inttra.mercury.database.AuroraDataSourceProvider;
import com.inttra.mercury.database.MyBatisConfigModule;
import io.dropwizard.Application;
import io.dropwizard.setup.Environment;
import org.eclipse.jetty.servlets.CrossOriginFilter;

import javax.servlet.DispatcherType;
import javax.servlet.FilterRegistration;
import java.util.*;

/**
 * Inttra Services
 */
public class InttraServer extends Application<DataSourceConfiguration> {

    private Injector injector = null;
    private Environment environment = null;

    private List<Module> guiceModules = new ArrayList<>();
    private List<Class> resourceList = null;
    private HashMap<String, HealthCheck> healthCheckMap = null;
    private List<Class<?>> myBatisMapperClasses = null;

    public static void start(String[] args, List<Module> guiceModules, List<Class> resourceList, HashMap<String, HealthCheck> healthCheckMap, List<Class<?>> myBatisMapperClasses) throws Exception {
        InttraServer inttraServer = new InttraServer();
        inttraServer.guiceModules = guiceModules;
        inttraServer.resourceList = resourceList;
        inttraServer.healthCheckMap = healthCheckMap;
        inttraServer.myBatisMapperClasses = myBatisMapperClasses;

        inttraServer.run(args);
    }

    /**
     * Starts the instance of the service.
     *
     * @param configuration Unused.
     * @param environment Operating environment in which the jersey web service is registered.
     * @throws Exception if something goes wrong.
     */
    public void run(
          DataSourceConfiguration configuration,
          Environment environment) throws Exception {

        this.environment = environment;

        if (myBatisMapperClasses != null) {
            MyBatisConfigModule myBatisConfigModule = new MyBatisConfigModule(myBatisMapperClasses, getAuroraDataSourceProvider(configuration));
            guiceModules.add(myBatisConfigModule);
        }

        registerGuiceModules(guiceModules);
        registerCORSFilter();
        registerResources(resourceList);
        registerHealthChecks(healthCheckMap);
        //TODO: Persistence Health Check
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
        if (resourceList != null) {
            for (Class resource : resourceList) {
                environment.jersey().register(injector.getInstance(resource));
            }
        }
    }

    private void registerCORSFilter() {
        FilterRegistration.Dynamic filter = environment.servlets().addFilter("CORSFilter", CrossOriginFilter.class);
        filter.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), false, environment.getApplicationContext().getContextPath() + "*");
        filter.setInitParameter("allowedOrigins", "*");
        filter.setInitParameter("allowedHeaders", "X-Requested-With,Content-Type,Accept,Origin");
        filter.setInitParameter("allowedMethods", "OPTIONS,GET,PUT,POST,DELETE,HEAD");
    }

    private AuroraDataSourceProvider getAuroraDataSourceProvider(DataSourceConfiguration configuration) {
        return new AuroraDataSourceProvider(environment, configuration.getDataSourceFactory(), "mysql");
    }

}
