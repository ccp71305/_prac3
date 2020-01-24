package com.inttra.mercury.registration;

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
public class CompanyRegistrationBundle implements Bundle {

    private JAXWSBundle<Object> jaxwsBundle;
    private ApplicationConfiguration applicationConfiguration;

    private static final String COMPANY_REGISTRATION_PATH = "/register";
    private static final String DEFAULT_ROOT_PATH = "/network/inttraparticipants";

    public CompanyRegistrationBundle() {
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

        EndpointBuilder endpointBuilder = new EndpointBuilder(COMPANY_REGISTRATION_PATH, implementorInstance);
        if(messageInInterceptor != null) {
            endpointBuilder.cxfInInterceptors(messageInInterceptor);
        }
        return jaxwsBundle.publishEndpoint(endpointBuilder);
    }
}
