package com.inttra.mercury.oceanschedules.process.outbound;

import com.google.inject.Injector;
import com.inttra.mercury.InttraServer;
import com.inttra.mercury.oceanschedules.process.common.listener.Listener;
import io.dropwizard.lifecycle.setup.LifecycleEnvironment;
import io.dropwizard.setup.Environment;
import mockit.Deencapsulation;
import mockit.Expectations;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the OceanSchedulesOutboundProcessorApplication class
 *
 */
@RunWith(JMockit.class)
public class OceanSchedulesOutboundProcessorApplicationTest {

    public OceanSchedulesOutboundProcessorApplicationTest() {
    }

    /**
     * Test of OceanSchedulesOutboundProcessorApplication, of class OceanSchedulesOutboundProcessorApplication
     *
     */
    @Test
    public void testOceanSchedulesOutboundProcessorApplicationTest() {
        System.out.println("testOceanSchedulesOutboundProcessorApplicationTest");
        new Expectations() {
            {
                new OceanSchedulesOutboundProcessorApplication();
                times = 1;
            }
        };
        OceanSchedulesOutboundProcessorApplication oceanSchedulesOutboundProcessorApplication = new OceanSchedulesOutboundProcessorApplication();
    }

    /**
     * Test of main method, of class OceanSchedulesOutboundProcessorApplication.
     *
     * @param inttraServer
     * @throws java.lang.Exception
     */
    @Test
    public void testMainSuccess(@Mocked InttraServer inttraServer) throws Exception {
        System.out.println("testMainSuccess");
        new Expectations() {
            {
                Deencapsulation.invoke(OceanSchedulesOutboundProcessorApplication.class,
                        "getConfiguredInttraServer");
            }
        };
        OceanSchedulesOutboundProcessorApplication.main(new String[1]);
        new Verifications() {
            {
                Deencapsulation.invoke(OceanSchedulesOutboundProcessorApplication.class,
                        "getConfiguredInttraServer");
                times = 1;
            }
        };
    }

    /**
     * Test of getConfiguredInttraServer method, of class OceanSchedulesOutboundProcessorApplication.
     *
     * @param inttraServer
     * @throws java.lang.Exception
     */
    @Test
    public void testGetConfiguredInttraServerSuccess(@Mocked InttraServer inttraServer) throws
            Exception {
        System.out.println("testGetConfiguredInttraServerSuccess");
        new Expectations() {
            {
                InttraServer.builder();
                result = InttraServer.builder();
            }
        };
        Deencapsulation.invoke(OceanSchedulesOutboundProcessorApplication.class,
                "getConfiguredInttraServer");
        new Verifications() {
            {
                InttraServer.builder();
                times = 1;
            }
        };
    }

    /**
     * Test of startListener method, of class OceanSchedulesOutboundProcessorApplication.
     *
     * @param environment
     * @param injector
     * @throws java.lang.Exception
     */
    @Test
    public void testStartListenerStartEnvironmentLifecycleSuccess(@Mocked Environment environment,
            @Mocked Injector injector) throws Exception {
        System.out.println("testStartListenerStartEnvironmentLifecycleSuccess");
        new Expectations() {
            {
                environment.lifecycle();
                result = new LifecycleEnvironment();
            }
        };
        Deencapsulation.invoke(OceanSchedulesOutboundProcessorApplication.class, "startListener",
                new Class<?>[]{Environment.class, Injector.class}, environment, injector);
        new Verifications() {
            {
                environment.lifecycle();
                times = 1;
            }
        };
    }

    /**
     * Test of startListener method, of class OceanSchedulesOutboundProcessorApplication.
     *
     * @param environment
     * @param injector
     * @throws java.lang.Exception
     */
    @Test
    public void testStartListenerGetInjectorInstanceSuccess(@Mocked Environment environment,
            @Mocked Injector injector) throws Exception {
        System.out.println("testStartListenerGetInjectorInstanceSuccess");
        new Expectations() {
            {
                injector.getInstance(Listener.class);
                result = injector.getInstance(Listener.class);
            }
        };
        Deencapsulation.invoke(OceanSchedulesOutboundProcessorApplication.class, "startListener",
                new Class<?>[]{Environment.class, Injector.class}, environment, injector);
        new Verifications() {
            {
                injector.getInstance(Listener.class);
                times = 1;
            }
        };
    }
}
