package com.inttra.mercury.SoapSupport;

import com.google.common.base.Strings;
import com.inttra.mercury.ServicePath;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.roskart.dropwizard.jaxws.EndpointBuilder;
import com.roskart.dropwizard.jaxws.JAXWSBundle;
import io.dropwizard.Bundle;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.interceptor.Interceptor;

import javax.xml.ws.Endpoint;

@Slf4j
public class SoapBundle implements Bundle {

    private JAXWSBundle<Object> jaxwsBundle;
    private ApplicationConfiguration applicationConfiguration;
    private static final String DEFAULT_ROOT_PATH = "/network/inttraparticipants";

    public SoapBundle() {
        jaxwsBundle = new JAXWSBundle<>(DEFAULT_ROOT_PATH);
    }

    /**
     * Initializes the application bootstrap.
     *
     * @param bootstrap the application bootstrap
     */
    @Override
    public void initialize(Bootstrap<?> bootstrap) {
        bootstrap.addBundle(jaxwsBundle);
    }

    /**
     * Initializes the application environment.
     *
     * @param environment the application environment
     */
    @Override
    public void run(Environment environment) {

    }


    public Endpoint publishEndpoint(Object implementorInstance, Interceptor messageInInterceptor) {
        if (jaxwsBundle == null) {
           throw new RuntimeException("JAXWSBundle cannot be null. Please initialize before pushlishing endpoint");
        }
        if (implementorInstance == null ) {
            throw new IllegalArgumentException("ImplementorInstance cannot be null");
        }

        Class<?> implmentationClass = implementorInstance.getClass();
        if (!implmentationClass.isAnnotationPresent(ServicePath.class)) {
            throw new IllegalArgumentException("Service Path Missing... please configure service path on class " + implmentationClass.getName());
        }

        ServicePath servicePath = implmentationClass.getAnnotation(ServicePath.class);

        if (Strings.isNullOrEmpty(servicePath.value())) {
            throw new IllegalArgumentException("Service Path value Missing... please configure service path on class " + implmentationClass.getName());
        }

        EndpointBuilder endpointBuilder = new EndpointBuilder(servicePath.value(), implementorInstance);
        if(messageInInterceptor != null) {
            endpointBuilder.cxfInInterceptors(messageInInterceptor);
        }
        return jaxwsBundle.publishEndpoint(endpointBuilder);
    }
}
