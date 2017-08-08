package com.inttra.mercury.filters;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import com.inttra.mercury.log.JerseyClientRequestLogger;
import java.io.IOException;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientResponseContext;
import junit.framework.Assert;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.slf4j.LoggerFactory;

/**
 * Test class for the JerseyClientRequestLoggingFilter class
 *
 */
@RunWith(JMockit.class)
public class JerseyClientRequestLoggingFilterTest {

    private JerseyClientRequestLoggingFilter jerseyClientRequestLoggingFilter;

    @Mocked
    private ClientRequestContext clientRequestContextMock;

    @Mocked
    private ClientResponseContext clientResponseContextMock;

    public JerseyClientRequestLoggingFilterTest() {
    }

    @Before
    public void setUp() {
        jerseyClientRequestLoggingFilter = new JerseyClientRequestLoggingFilter();
    }

    /**
     * Test of request filter method, of class JerseyClientRequestLoggingFilter.
     * success level DEBUG
     *
     * @param mockInstance
     */
    @Test
    public void testRequestFilterSuccess(@Mocked JerseyClientRequestLogger mockInstance) {
        System.out.println("testRequestFilterSuccess");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.DEBUG);

        try {
            jerseyClientRequestLoggingFilter.filter(clientRequestContextMock);
            new Verifications() {
                {
                    mockInstance.logRequest(clientRequestContextMock);
                    minTimes = 1;
                    maxTimes = 1;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of request filter method, of class JerseyClientRequestLoggingFilter.
     * log level INFO
     *
     * @param mockInstance
     */
    @Test
    public void testRequestFilterLogLevelINFO(@Mocked JerseyClientRequestLogger mockInstance) {
        System.out.println("testRequestFilterLogLevelINFO");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);

        try {
            jerseyClientRequestLoggingFilter.filter(clientRequestContextMock);
            new Verifications() {
                {
                    mockInstance.logRequest(clientRequestContextMock);
                    minTimes = 0;
                    maxTimes = 0;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of request filter method, of class JerseyClientRequestLoggingFilter.
     * log level ERROR
     *
     * @param mockInstance
     */
    @Test
    public void testRequestFilterLogLevelError(@Mocked JerseyClientRequestLogger mockInstance) {
        System.out.println("testRequestFilterLogLevelError");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.ERROR);

        try {
            jerseyClientRequestLoggingFilter.filter(clientRequestContextMock);
            new Verifications() {
                {
                    mockInstance.logRequest(clientRequestContextMock);
                    minTimes = 0;
                    maxTimes = 0;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of request filter method, of class JerseyClientRequestLoggingFilter.
     * success log level ALL
     *
     * @param mockInstance
     */
    @Test
    public void testRequestFilterSuccessLogLevelALL(@Mocked JerseyClientRequestLogger mockInstance) {
        System.out.println("testRequestFilterLogLevelError");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.ALL);

        try {
            jerseyClientRequestLoggingFilter.filter(clientRequestContextMock);
            new Verifications() {
                {
                    mockInstance.logRequest(clientRequestContextMock);
                    minTimes = 1;
                    maxTimes = 1;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of response filter method, of class
     * JerseyClientRequestLoggingFilter. success level DEBUG
     *
     * @param mockInstance
     */
    @Test
    public void testResponseFilterSuccess(@Mocked JerseyClientRequestLogger mockInstance) {
        System.out.println("testResponseFilterSuccess");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.DEBUG);

        try {
            jerseyClientRequestLoggingFilter.filter(clientRequestContextMock, clientResponseContextMock);
            new Verifications() {
                {
                    mockInstance.logResponse(clientResponseContextMock);
                    minTimes = 1;
                    maxTimes = 1;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of response filter method, of class
     * JerseyClientRequestLoggingFilter. log level INFO
     *
     * @param mockInstance
     */
    @Test
    public void testResponseFilterLogLevelINFO(@Mocked JerseyClientRequestLogger mockInstance) {
        System.out.println("testResponseFilterLogLevelINFO");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.INFO);

        try {
            jerseyClientRequestLoggingFilter.filter(clientRequestContextMock, clientResponseContextMock);
            new Verifications() {
                {
                    mockInstance.logResponse(clientResponseContextMock);
                    minTimes = 0;
                    maxTimes = 0;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of response filter method, of class
     * JerseyClientRequestLoggingFilter. log level ERROR
     *
     * @param mockInstance
     */
    @Test
    public void testResponseFilterLogLevelError(@Mocked JerseyClientRequestLogger mockInstance) {
        System.out.println("testResponseFilterLogLevelError");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.ERROR);

        try {
            jerseyClientRequestLoggingFilter.filter(clientRequestContextMock, clientResponseContextMock);
            new Verifications() {
                {
                    mockInstance.logResponse(clientResponseContextMock);
                    minTimes = 0;
                    maxTimes = 0;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }

    /**
     * Test of response filter method, of class
     * JerseyClientRequestLoggingFilter. success log level ALL
     *
     * @param mockInstance
     */
    @Test
    public void testResponseFilterSuccessLogLevelALL(@Mocked JerseyClientRequestLogger mockInstance) {
        System.out.println("testResponseFilterSuccessLogLevelALL");
        Logger root = (Logger) LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        root.setLevel(Level.ALL);

        try {
            jerseyClientRequestLoggingFilter.filter(clientRequestContextMock, clientResponseContextMock);
            new Verifications() {
                {
                    mockInstance.logResponse(clientResponseContextMock);
                    minTimes = 1;
                    maxTimes = 1;
                }
            };
        } catch (IOException ex) {
            Assert.fail("IOException occurred ");
        }
    }
}
