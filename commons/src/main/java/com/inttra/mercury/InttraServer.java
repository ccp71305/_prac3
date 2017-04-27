package com.inttra.mercury;

import com.codahale.metrics.health.HealthCheck;
import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Module;
import com.inttra.mercury.config.NetworkServicesConfiguration;
import io.dropwizard.Application;
import io.dropwizard.Configuration;
import io.dropwizard.setup.Environment;
import lombok.Data;
import lombok.Setter;
import org.eclipse.jetty.servlets.CrossOriginFilter;

import javax.servlet.DispatcherType;
import javax.servlet.FilterRegistration;
import java.util.*;

/**
 * Inttra Services
 */
public abstract class InttraServer<T extends Configuration> extends Application<T> {

    private Injector injector = null;

    @Setter
    private Environment environment = null;


    private List<Module> guiceModules = null;

    @Setter
    private List<Class> resourceList = null;

    @Setter
    private HashMap<String, HealthCheck> healthCheckMap = null;

    protected void registerGuiceModules(List<Module> guiceModules) {
        injector = Guice.createInjector(guiceModules);
    }

    protected void registerHealthChecks(HashMap<String, HealthCheck> healthCheckMap) {
        for (Map.Entry<String, HealthCheck> healthCheck : healthCheckMap.entrySet()) {
            environment.healthChecks().register(healthCheck.getKey(), healthCheck.getValue());
        }
    }

    protected void registerResources(List<Class> resourceList) {
        for (Class resource : resourceList) {
            environment.jersey().register(injector.getInstance(resource));
        }
    }

    protected void registerCORSFilter() {
        FilterRegistration.Dynamic filter = environment.servlets().addFilter("CORSFilter", CrossOriginFilter.class);
        filter.addMappingForUrlPatterns(EnumSet.of(DispatcherType.REQUEST), false, environment.getApplicationContext().getContextPath() + "*");
        filter.setInitParameter("allowedOrigins", "*");
        filter.setInitParameter("allowedHeaders", "X-Requested-With,Content-Type,Accept,Origin");
        filter.setInitParameter("allowedMethods", "OPTIONS,GET,PUT,POST,DELETE,HEAD");
    }

    protected AuroraDataSourceProvider getAuroraDataSourceProvider(NetworkServicesConfiguration configuration) {
        return new AuroraDataSourceProvider(environment, configuration.getDataSourceFactory(), "mysql");
    }

}
