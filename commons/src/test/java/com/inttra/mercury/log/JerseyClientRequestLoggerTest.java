package com.inttra.mercury.log;

import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientResponseContext;
import mockit.Mocked;
import mockit.Verifications;
import org.junit.Before;
import org.junit.Test;

/**
 * Test class for the JerseyClientRequestLogger class
 *
 */
public class JerseyClientRequestLoggerTest {

    private JerseyClientRequestLogger jerseyClientRequestLogger;

    private JerseyClientRequestLoggerMockUp jerseyClientRequestLoggerMockUp;

    @Mocked
    private ClientRequestContext clientRequestContextMock;

    @Mocked
    private ClientResponseContext clientResponseContextMock;

    public JerseyClientRequestLoggerTest() {
    }

    @Before
    public void setUp() {
        jerseyClientRequestLoggerMockUp = new JerseyClientRequestLoggerMockUp();
    }

    /**
     * Test of logRequest method, of class MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testLogRequestSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testLogRequestSuccess");
        jerseyClientRequestLoggerMockUp.initializeLogRequestSuccessMockUp();
        jerseyClientRequestLogger = new JerseyClientRequestLogger(mercuryRequestConsoleLogAppender);

        jerseyClientRequestLogger.logRequest(clientRequestContextMock);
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
     * Test of logRequest method, of class MercuryServiceRequestLogger. success
     *
     * @param mercuryRequestConsoleLogAppender
     */
    @Test
    public void testLogResponseSuccess(@Mocked MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        System.out.println("testLogResponseSuccess");
        jerseyClientRequestLoggerMockUp.initializeLogResponseSuccessMockUp();
        jerseyClientRequestLogger = new JerseyClientRequestLogger(mercuryRequestConsoleLogAppender);

        jerseyClientRequestLogger.logResponse(clientResponseContextMock);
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

}
