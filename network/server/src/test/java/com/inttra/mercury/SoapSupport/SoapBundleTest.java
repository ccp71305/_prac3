package com.inttra.mercury.SoapSupport;

import com.inttra.mercury.ServicePath;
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

public class SoapBundleTest {
    private SoapBundle soapBundle;
    private static final String endpointPathToPublish = "/serviceendpoint";
    @Mock
    private ApplicationConfiguration configuration;

    @Mock
    private Application<ApplicationConfiguration> application;

    @Before
    public void setUp() throws Exception {
        this.soapBundle = new SoapBundle();
        soapBundle.initialize(new Bootstrap(application));
    }

    @Test(expected = IllegalArgumentException.class)
    public void publishEndpointWithException() {
        Object serviceInstance = new Object();
        Interceptor inInterceptor = new TestInterceptor();
        soapBundle.publishEndpoint(serviceInstance, inInterceptor);
    }

    @Test
    public void publishEndpoint() {
        SoapServiceImplmetationTestClass testClass = new SoapServiceImplmetationTestClass();
        Interceptor inInterceptor = new TestInterceptor();
        Endpoint endpoint = soapBundle.publishEndpoint(testClass, inInterceptor);
        assertNotNull(endpoint);
        assertEquals(testClass, endpoint.getImplementor());
    }

    private class TestInterceptor implements Interceptor<Message> {

        @Override
        public void handleMessage(Message message) throws Fault {

        }

        @Override
        public void handleFault(Message message) {

        }
    }

    @ServicePath(value = endpointPathToPublish)
    private class SoapServiceImplmetationTestClass {

    }
}
