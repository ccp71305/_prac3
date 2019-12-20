package com.inttra.mercury.registration;

import com.google.common.base.Strings;
import com.inttra.mercury.config.ApplicationConfiguration;
import com.roskart.dropwizard.jaxws.EndpointBuilder;
import com.roskart.dropwizard.jaxws.JAXWSBundle;
import io.dropwizard.Bundle;
import io.dropwizard.server.DefaultServerFactory;
import io.dropwizard.setup.Bootstrap;
import io.dropwizard.setup.Environment;
import lombok.extern.slf4j.Slf4j;
import org.apache.cxf.interceptor.Interceptor;

import javax.xml.ws.Endpoint;

@Slf4j
public class CompanyRegistrationBundle implements Bundle {

    private JAXWSBundle<Object> jaxwsBundle;
    private ApplicationConfiguration applicationConfiguration;

    private static final String COMPANY_REGISTRATION_PATH = "/companyregistration";
    private static final String DEFAULT_ROOT_PATH = "/network";

    public CompanyRegistrationBundle() {
        String soapRootPath = getApplicationRootPath() + "/soap";
        jaxwsBundle = new JAXWSBundle<>(soapRootPath);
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


    private String getApplicationRootPath() {
        String applicationRootPath = null;
        if (applicationConfiguration != null) {
            if (applicationConfiguration.getServerFactory() instanceof DefaultServerFactory) {
                applicationRootPath = ((DefaultServerFactory) applicationConfiguration.getServerFactory()).getJerseyRootPath().orElse(null);
            }
        }
        return Strings.isNullOrEmpty(applicationRootPath) ? DEFAULT_ROOT_PATH : applicationRootPath;
    }

    public Endpoint publishEndpoint(Object implementorInstance, Interceptor messageInInterceptor) {
        if (implementorInstance != null && messageInInterceptor != null && jaxwsBundle != null) {
            EndpointBuilder endpointBuilder = new EndpointBuilder(COMPANY_REGISTRATION_PATH, implementorInstance)
                    .cxfInInterceptors(messageInInterceptor);
            return jaxwsBundle.publishEndpoint(endpointBuilder);
        }
        return null;
    }
}
