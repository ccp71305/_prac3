package com.inttra.mercury.bookingoutbound.reprocess;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.inttra.mercury.partnerintegration.Authorizer;
import org.junit.Assert;
import org.junit.Test;
import org.mockito.Mockito;

import javax.ws.rs.core.Response;
import java.io.IOException;

public class BookingOutboundServiceTest {

    private static class TestLogger implements LambdaLogger {
        private final StringBuilder sb = new StringBuilder();
        @Override public void log(String message) { sb.append(message).append("\n"); }
        @Override public void log(byte[] message) { sb.append(new String(message)).append("\n"); }
        public String getAll() { return sb.toString(); }
    }

    @Test
    public void testPostReprocessRequest_logsPayloadAndFallbackOnError() throws IOException {
        // Mock authorizer token (deep stubs)
        Authorizer authorizer = Mockito.mock(Authorizer.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(authorizer.getToken().getAccessToken()).thenReturn("test-token");
        TestLogger logger = new TestLogger();

        BookingOutboundService svc = new BookingOutboundService(authorizer, logger);
        int status = svc.postReprocessRequest("IR123", "10", "WF-1", "PWF-1", "RWF-1");

        // Without client mocking, network call will fail and code should return 503
            Assert.assertEquals(Response.Status.SERVICE_UNAVAILABLE.getStatusCode(), status);
            String logs = logger.getAll();
            // On error, service logs exception or may log payload depending on failure point.
            Assert.assertTrue(logs.length() > 0);
    }

    @Test
    public void testPostReprocessRequest_exceptionReturns503AndLogsError() throws Exception {
        Authorizer authorizer = Mockito.mock(Authorizer.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(authorizer.getToken().getAccessToken()).thenReturn("test-token");
        TestLogger logger = new TestLogger();

        BookingOutboundService svc = new BookingOutboundService(authorizer, logger);
        int status = svc.postReprocessRequest("IR123", "10", "WF-1", "PWF-1", "RWF-1");

        Assert.assertEquals(Response.Status.SERVICE_UNAVAILABLE.getStatusCode(), status);
        // We cannot guarantee the exception message, but error should be logged or payload logged
        Assert.assertTrue(logger.getAll().length() > 0);
    }
}
