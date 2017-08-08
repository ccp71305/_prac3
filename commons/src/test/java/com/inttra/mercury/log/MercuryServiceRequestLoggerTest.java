package com.inttra.mercury.log;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.core.MultivaluedHashMap;
import javax.ws.rs.core.MultivaluedMap;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.Verifications;
import mockit.integration.junit4.JMockit;
import org.assertj.core.util.Lists;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Test class for the MercuryServiceRequestLogger class
 *
 */
@RunWith(JMockit.class)
public class MercuryServiceRequestLoggerTest {

    private MercuryServiceRequestLogger mercuryServiceRequestLogger;

    private MercuryServiceRequestLoggerMockUp mercuryServiceRequestLoggerMockUp;

    @Mocked
    private ContainerRequestContext containerRequestContextMock;

    @Mocked
    private ContainerResponseContext containerResponseContextMock;

    public MercuryServiceRequestLoggerTest() {
    }

    @Before
    public void setUp() {
        mercuryServiceRequestLoggerMockUp = new MercuryServiceRequestLoggerMockUp();
    }

    /**
     * Test of logRequest method, of class MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testLogRequestSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testLogRequestSuccess");
        mercuryServiceRequestLoggerMockUp.initializeLogRequestSuccessMockUp();
        mercuryServiceRequestLogger = new MercuryServiceRequestLogger(mercuryRequestConsoleLogAppender);

        mercuryServiceRequestLogger.logRequest(containerRequestContextMock);
        new Verifications() {
            {
                mercuryRequestConsoleLogAppender.initializeBuffer(anyString);
                minTimes = 1;
                maxTimes = 1;
                mercuryRequestConsoleLogAppender.appendToBuffer(anyString, anyString);
                minTimes = 0;
                maxTimes = 0;
                mercuryRequestConsoleLogAppender.appendToLog();
                minTimes = 1;
                maxTimes = 1;

            }
        };
    }

    /**
     * Test of logRequest method, of class MercuryServiceRequestLogger.
     * exception extract payload
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testLogRequestExceptionExtractPayload(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("logRequestSuccess");
        mercuryServiceRequestLoggerMockUp.initializeLogRequestExceptionExtractPayloadMockUp();
        mercuryServiceRequestLogger = new MercuryServiceRequestLogger(mercuryRequestConsoleLogAppender);

        mercuryServiceRequestLogger.logRequest(containerRequestContextMock);
        new Verifications() {
            {
                mercuryRequestConsoleLogAppender.initializeBuffer(anyString);
                minTimes = 1;
                maxTimes = 1;
                mercuryRequestConsoleLogAppender.appendToBuffer(anyString, anyString);
                minTimes = 1;
                maxTimes = 1;
                mercuryRequestConsoleLogAppender.appendToLog();
                minTimes = 1;
                maxTimes = 1;

            }
        };
    }

    /**
     * Test of logResponse method, of class MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testLogResponseSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testLogResponseSuccess");
        mercuryServiceRequestLoggerMockUp.initializeLogResponseSuccessMockUp();
        mercuryServiceRequestLogger = new MercuryServiceRequestLogger(mercuryRequestConsoleLogAppender);

        mercuryServiceRequestLogger.logRequest(containerRequestContextMock);
        new Verifications() {
            {
                mercuryRequestConsoleLogAppender.initializeBuffer(anyString);
                minTimes = 1;
                maxTimes = 1;
                mercuryRequestConsoleLogAppender.appendToLog();
                minTimes = 1;
                maxTimes = 1;

            }
        };
    }

    /**
     * Test of extractRequestAttributesToBuffer method, of class
     * MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testExtractRequestAttributesToBufferSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testExtractRequestAttributesToBufferSuccess");
        mercuryServiceRequestLogger = new MercuryServiceRequestLogger(mercuryRequestConsoleLogAppender);
        Deencapsulation.invoke(mercuryServiceRequestLogger, "extractRequestAttributesToBuffer", new Class<?>[]{ContainerRequestContext.class}, containerRequestContextMock);
        new Verifications() {
            {
                mercuryRequestConsoleLogAppender.appendToBuffer(anyString, anyString);
                minTimes = 4;
                maxTimes = 4;
            }
        };
    }

    /**
     * Test of extractResponseAttributesToBuffer method, of class
     * MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testExtractResponseAttributesToBufferSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testExtractResponseAttributesToBufferSuccess");
        mercuryServiceRequestLogger = new MercuryServiceRequestLogger(mercuryRequestConsoleLogAppender);
        Deencapsulation.invoke(mercuryServiceRequestLogger, "extractResponseAttributesToBuffer", new Class<?>[]{ContainerResponseContext.class}, containerResponseContextMock);
        new Verifications() {
            {
                mercuryRequestConsoleLogAppender.appendToBuffer(anyString, anyString);
                minTimes = 6;
                maxTimes = 6;
            }
        };
    }

    /**
     * Test of extractRequestHeadersToBuffer method, of class
     * MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testExtractRequestHeadersToBufferSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testExtractRequestHeadersToBufferSuccess");
        MultivaluedMap map = new MultivaluedHashMap();
        map.put("header1", Lists.newArrayList("value1"));
        mercuryServiceRequestLogger = new MercuryServiceRequestLogger(mercuryRequestConsoleLogAppender);
        Deencapsulation.invoke(mercuryServiceRequestLogger, "extractRequestHeadersToBuffer", new Class<?>[]{MultivaluedMap.class}, map);
        new Verifications() {
            {
                mercuryRequestConsoleLogAppender.appendHeaders(anyString, withNotNull());
                minTimes = 1;
                maxTimes = 1;
            }
        };
    }

    /**
     * Test of extractResponseHeadersToBuffer method, of class
     * MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testExtractResponseHeadersToBufferSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testExtractResponseHeadersToBufferSuccess");
        MultivaluedMap map = new MultivaluedHashMap();
        map.put("header", Lists.newArrayList("value1"));
        mercuryServiceRequestLogger = new MercuryServiceRequestLogger(mercuryRequestConsoleLogAppender);
        Deencapsulation.invoke(mercuryServiceRequestLogger, "extractResponseHeadersToBuffer", new Class<?>[]{MultivaluedMap.class}, map);
        new Verifications() {
            {
                mercuryRequestConsoleLogAppender.appendObjectHeaders(anyString, withNotNull());
                minTimes = 1;
                maxTimes = 1;
            }
        };
    }

    /**
     * Test of extractResponsePayloadToBuffer method, of class
     * MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testExtractResponsePayloadToBufferSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testExtractResponsePayloadToBufferSuccess");
        mercuryServiceRequestLogger = new MercuryServiceRequestLogger(mercuryRequestConsoleLogAppender);
        Deencapsulation.invoke(mercuryServiceRequestLogger, "extractResponsePayloadToBuffer", new Class<?>[]{Object.class}, new Object());
        new Verifications() {
            {
                mercuryRequestConsoleLogAppender.appendObjectPayload(anyString, withNotNull());
                minTimes = 1;
                maxTimes = 1;
            }
        };
    }
}
