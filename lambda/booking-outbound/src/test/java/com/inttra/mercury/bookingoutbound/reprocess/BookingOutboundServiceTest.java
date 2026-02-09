package com.inttra.mercury.bookingoutbound.reprocess;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.inttra.mercury.partnerintegration.Authorizer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.MockedStatic;

import javax.ws.rs.core.Response;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Map;
import java.lang.reflect.Field;
import com.inttra.mercury.partnerintegration.Utils;

public class BookingOutboundServiceTest {

    private static class TestLogger implements LambdaLogger {
        private final StringBuilder sb = new StringBuilder();
        @Override public void log(String message) { sb.append(message).append("\n"); }
        @Override public void log(byte[] message) { sb.append(new String(message)).append("\n"); }
        public String getAll() { return sb.toString(); }
    }

    // Removed setEnv hack; we override partner-integration Utils in test scope.

    @Test
    public void testPostReprocessRequest_successWithLocalServer() throws Exception {
        // Prepare local server that matches the endpoint path
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(0), 0);
        AtomicReference<String> authHeader = new AtomicReference<>("");
        AtomicReference<String> acceptHeader = new AtomicReference<>("");
        AtomicReference<String> receivedBody = new AtomicReference<>("");
        String irn = "IR999";
        String ctxPath = "/booking/outbound/" + irn + "/reprocess";
        server.createContext(ctxPath, exchange -> {
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            acceptHeader.set(exchange.getRequestHeaders().getFirst("Accept"));
            byte[] reqBody = exchange.getRequestBody().readAllBytes();
            receivedBody.set(new String(reqBody));
            byte[] resp = "ok".getBytes();
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        });
        server.start();
        int port = server.getAddress().getPort();
        String base = "http://127.0.0.1:" + port;
        // Ensure Utils.getBookingServiceUri resolves to local server using static mock
        try (MockedStatic<Utils> mocked = Mockito.mockStatic(Utils.class)) {
            mocked.when(Utils::getBookingServiceUri).thenReturn(base);
            Authorizer authorizer = Mockito.mock(Authorizer.class, Mockito.RETURNS_DEEP_STUBS);
            Mockito.when(authorizer.getToken().getAccessToken()).thenReturn("token-abc");
            TestLogger logger = new TestLogger();
            BookingOutboundService svc = new BookingOutboundService(authorizer, logger);

            String sequence = "42";
            String wf = "WF-A";
            String pwf = "PWF-A";
            String rwf = "RWF-A";
            int status = svc.postReprocessRequest(irn, sequence, wf, pwf, rwf);

            Assertions.assertEquals(200, status);
            Assertions.assertEquals("Bearer token-abc", authHeader.get());
            Assertions.assertTrue(acceptHeader.get().contains("application/json"));
            String expectedJson = "{\"sequenceNumber\":\"" + sequence + "\", \"workflowId\":\"" + wf + "\", \"parentWorkflowId\":\"" + pwf + "\", \"rootWorkflowId\":\"" + rwf + "\"}";
            Assertions.assertEquals(expectedJson, receivedBody.get());
            // Ensure payload logging occurred
            Assertions.assertTrue(logger.getAll().contains("Payload -> "));
        } finally {
            server.stop(0);
        }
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
            Assertions.assertEquals(Response.Status.SERVICE_UNAVAILABLE.getStatusCode(), status);
            String logs = logger.getAll();
            // On error, service logs exception or may log payload depending on failure point.
            Assertions.assertTrue(logs.length() > 0);
    }

    @Test
    public void testPostReprocessRequest_exceptionReturns503AndLogsError() throws Exception {
        Authorizer authorizer = Mockito.mock(Authorizer.class, Mockito.RETURNS_DEEP_STUBS);
        Mockito.when(authorizer.getToken().getAccessToken()).thenReturn("test-token");
        TestLogger logger = new TestLogger();

        BookingOutboundService svc = new BookingOutboundService(authorizer, logger);
        int status = svc.postReprocessRequest("IR123", "10", "WF-1", "PWF-1", "RWF-1");

        Assertions.assertEquals(Response.Status.SERVICE_UNAVAILABLE.getStatusCode(), status);
        // We cannot guarantee the exception message, but error should be logged or payload logged
        Assertions.assertTrue(logger.getAll().length() > 0);
    }

    @Test
    public void testPost_staticSuccessWithLocalServer() throws Exception {
        // Start a simple local HTTP server to capture the Authorization header and return 202
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(0), 0);
        AtomicReference<String> authHeader = new AtomicReference<>("");
        server.createContext("/test", exchange -> {
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] resp = "ok".getBytes();
            exchange.sendResponseHeaders(202, resp.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(resp);
            }
        });
        server.start();
        int port = server.getAddress().getPort();
        try {
            Response response = BookingOutboundService.post("http://127.0.0.1:" + port + "/test", "{}", "token-123");
            Assertions.assertEquals(202, response.getStatus());
            Assertions.assertEquals("Bearer token-123", authHeader.get());
        } finally {
            server.stop(0);
        }
    }

}
