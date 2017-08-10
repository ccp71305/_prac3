package com.inttra.mercury.filters;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import com.inttra.mercury.log.MercuryServiceRequestLogger;
import java.io.IOException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import junit.framework.Assert;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.LoggerFactory;

/**
 * Test class for the MercuryRequestLoggingFilter class
 *
 */
@RunWith(JMockit.class)
public class MercuryRequestLoggingFilterTest {

    private MercuryRequestLoggingFilter mercuryRequestLoggingFilter;

    @Mocked
    private ContainerRequestContext containerRequestContextMock;

    @Mocked
    private ContainerResponseContext containerResponseContextMock;

    public MercuryRequestLoggingFilterTest() {
    }

    @Before
    public void setUp() {
        mercuryRequestLoggingFilter = new MercuryRequestLoggingFilter();
    }

    /**
     * Test of request filter method, of class MercuryRequestLoggingFilter. success level DEBUG
     *
     * @param mockInstance
     */
    @Test
    public void testRequestFilterSuccess(@Mocked MercuryServiceRequestLogger mockInstance) {
        System.out.println("testRequestFilterSuccess");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.DEBUG);

        try {
            mercuryRequestLoggingFilter.filter(containerRequestContextMock);
            new Verifications() {
                {
                    mockInstance.logRequest(containerRequestContextMock);
                    minTimes = 1;
                    maxTimes = 1;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of request filter method, of class MercuryRequestLoggingFilter. log level INFO
     *
     * @param mockInstance
     */
    @Test
    public void testRequestFilterLogLevelINFO(@Mocked MercuryServiceRequestLogger mockInstance) {
        System.out.println("testRequestFilterLogLevelINFO");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);

        try {
            mercuryRequestLoggingFilter.filter(containerRequestContextMock);
            new Verifications() {
                {
                    mockInstance.logRequest(containerRequestContextMock);
                    minTimes = 0;
                    maxTimes = 0;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of request filter method, of class MercuryRequestLoggingFilter. log level ERROR
     *
     * @param mockInstance
     */
    @Test
    public void testRequestFilterLogLevelError(@Mocked MercuryServiceRequestLogger mockInstance) {
        System.out.println("testRequestFilterLogLevelError");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.ERROR);

        try {
            mercuryRequestLoggingFilter.filter(containerRequestContextMock);
            new Verifications() {
                {
                    mockInstance.logRequest(containerRequestContextMock);
                    minTimes = 0;
                    maxTimes = 0;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of request filter method, of class MercuryRequestLoggingFilter. success log level ALL
     *
     * @param mockInstance
     */
    @Test
    public void testRequestFilterSuccessLogLevelALL(@Mocked MercuryServiceRequestLogger mockInstance) {
        System.out.println("testRequestFilterLogLevelError");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.ALL);

        try {
            mercuryRequestLoggingFilter.filter(containerRequestContextMock);
            new Verifications() {
                {
                    mockInstance.logRequest(containerRequestContextMock);
                    minTimes = 1;
                    maxTimes = 1;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of response filter method, of class MercuryRequestLoggingFilter. success level DEBUG
     *
     * @param mockInstance
     */
    @Test
    public void testResponseFilterSuccess(@Mocked MercuryServiceRequestLogger mockInstance) {
        System.out.println("testResponseFilterSuccess");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.DEBUG);

        try {
            mercuryRequestLoggingFilter.filter(containerRequestContextMock,
                    containerResponseContextMock);
            new Verifications() {
                {
                    mockInstance.logResponse(containerResponseContextMock);
                    minTimes = 1;
                    maxTimes = 1;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of response filter method, of class MercuryRequestLoggingFilter. log level INFO
     *
     * @param mockInstance
     */
    @Test
    public void testResponseFilterLogLevelINFO(@Mocked MercuryServiceRequestLogger mockInstance) {
        System.out.println("testResponseFilterLogLevelINFO");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);

        try {
            mercuryRequestLoggingFilter.filter(containerRequestContextMock,
                    containerResponseContextMock);
            new Verifications() {
                {
                    mockInstance.logResponse(containerResponseContextMock);
                    minTimes = 0;
                    maxTimes = 0;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of response filter method, of class MercuryRequestLoggingFilter. log level ERROR
     *
     * @param mockInstance
     */
    @Test
    public void testResponseFilterLogLevelError(@Mocked MercuryServiceRequestLogger mockInstance) {
        System.out.println("testResponseFilterLogLevelError");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.ERROR);

        try {
            mercuryRequestLoggingFilter.filter(containerRequestContextMock,
                    containerResponseContextMock);
            new Verifications() {
                {
                    mockInstance.logResponse(containerResponseContextMock);
                    minTimes = 0;
                    maxTimes = 0;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of response filter method, of class MercuryRequestLoggingFilter. success log level ALL
     *
     * @param mockInstance
     */
    @Test
    public void testResponseFilterSuccessLogLevelALL(
            @Mocked MercuryServiceRequestLogger mockInstance) {
        System.out.println("testResponseFilterSuccessLogLevelALL");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.ALL);

        try {
            mercuryRequestLoggingFilter.filter(containerRequestContextMock,
                    containerResponseContextMock);
            new Verifications() {
                {
                    mockInstance.logResponse(containerResponseContextMock);
                    minTimes = 1;
                    maxTimes = 1;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }
}
