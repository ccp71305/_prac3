package com.inttra.mercury;

import com.amazonaws.services.route53domains.model.CountryCode;
import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.config.DataSourceConfiguration;
import com.inttra.mercury.database.AuroraDataSourceProvider;
import com.inttra.mercury.database.MyBatisConfigModule;
import io.dropwizard.Application;
import io.dropwizard.setup.Environment;
import javafx.concurrent.Task;
import lombok.Setter;
import org.eclipse.jetty.servlets.CrossOriginFilter;

import javax.servlet.DispatcherType;
import javax.servlet.FilterRegistration;
import java.util.*;

/**
 * Inttra Server
 */
public class InttraServer extends Application<DataSourceConfiguration> {

    private Injector injector = null;
    private Environment environment = null;

    protected List<Module> guiceModules = new ArrayList<>();
    protected List<Class> resourceList = null;
    protected List<Class> taskList = null;
    protected HashMap<String, HealthCheck> healthCheckMap = null;
    protected List<Class<?>> myBatisMapperClasses = null;

    public static InttraServer build(List<Module> guiceModules, List<Class> resourceList, List<Class> taskList, HashMap<String, HealthCheck> healthCheckMap, List<Class<?>> myBatisMapperClasses) throws Exception {
        InttraServer inttraServer = new InttraServer();
        inttraServer.guiceModules = guiceModules;
        inttraServer.resourceList = resourceList;
        inttraServer.healthCheckMap = healthCheckMap;
        inttraServer.myBatisMapperClasses = myBatisMapperClasses;
        inttraServer.taskList = taskList;

        return inttraServer;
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

        registerTasks(taskList);
        //TODO: Persistence Health Check
    }

    private void registerTasks(List<Class> taskList) {
        if (taskList != null) {
            for (Class task : taskList) {
                io.dropwizard.servlets.tasks.Task task1 = (io.dropwizard.servlets.tasks.Task) injector.getInstance(task);
                environment.admin().addTask(task1);
            }
        }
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
