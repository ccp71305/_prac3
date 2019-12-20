package com.inttra.mercury.registration;

import com.inttra.mercury.config.ApplicationConfiguration;
import io.dropwizard.Application;
import io.dropwizard.setup.Bootstrap;
import org.apache.cxf.interceptor.Fault;
import org.apache.cxf.interceptor.Interceptor;
import org.apache.cxf.message.Message;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;

import javax.xml.ws.Endpoint;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

public class CompanyRegistrationBundleTest {

    private CompanyRegistrationBundle companyRegistrationBundle;
    private static String endpointPathToPublish = "/serviceendpoint";
    @Mock
    private ApplicationConfiguration configuration;

    @Mock
    private Application<ApplicationConfiguration> application;

    @Before
    public void setUp() throws Exception {
        this.companyRegistrationBundle = new CompanyRegistrationBundle();
        companyRegistrationBundle.initialize(new Bootstrap(application));
    }

    @Test
    public void publishEndpoint() {
        Object serviceInstance = new Object();
        Interceptor inInterceptor = new TestInterceptor();
        Endpoint endpoint = companyRegistrationBundle.publishEndpoint(serviceInstance, inInterceptor);
        assertNotNull(endpoint);
        assertEquals(serviceInstance, endpoint.getImplementor());
    }

    private class TestInterceptor implements Interceptor<Message> {

        @Override
        public void handleMessage(Message message) throws Fault {

        }

        @Override
        public void handleFault(Message message) {

        }
    }
}
