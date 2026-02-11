package com.inttra.mercury.partnerintegration.booking;

import com.amazonaws.services.lambda.runtime.LambdaLogger;
import com.inttra.mercury.partnerintegration.Authorizer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.util.concurrent.atomic.AtomicReference;

public class OutboundServiceTest {

    private static class TestLogger implements LambdaLogger {
        private final StringBuilder sb = new StringBuilder();
        @Override public void log(String message) { sb.append(message).append("\n"); }
        @Override public void log(byte[] message) { sb.append(new String(message)).append("\n"); }
        public String getAll() { return sb.toString(); }
    }

    @Test
    public void testPostPartnerIntegrationSubscriptionRequest_true() throws Exception {
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(0), 0);
        AtomicReference<String> authHeader = new AtomicReference<>("");
        AtomicReference<URI> requestedUri = new AtomicReference<>();
        server.createContext("/booking/outbound/partnerintegration", exchange -> {
            requestedUri.set(exchange.getRequestURI());
            authHeader.set(exchange.getRequestHeaders().getFirst("Authorization"));
            byte[] resp = "true".getBytes();
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(resp); }
        });
        server.start();
        int port = server.getAddress().getPort();
        try (MockedStatic<com.inttra.mercury.partnerintegration.Utils> utilsMock = Mockito.mockStatic(com.inttra.mercury.partnerintegration.Utils.class)) {
            utilsMock.when(com.inttra.mercury.partnerintegration.Utils::getBookingServiceUri)
                    .thenReturn("http://127.0.0.1:" + port);

            Authorizer authorizer = Mockito.mock(Authorizer.class, Mockito.RETURNS_DEEP_STUBS);
            Mockito.when(authorizer.getToken().getTokenType()).thenReturn("Bearer");
            Mockito.when(authorizer.getToken().getAccessToken()).thenReturn("pi-token");
            TestLogger logger = new TestLogger();

            OutboundService svc = new OutboundService(authorizer, logger);
            boolean result = svc.postPartnerIntegrationSubscriptionRequest("BID-1", "77", "INTTRA-123");
            Assertions.assertTrue(result);

            Assertions.assertEquals("Bearer pi-token", authHeader.get());
            // Verify query params
            String query = requestedUri.get().getQuery();
            Assertions.assertTrue(query.contains("bookingId=BID-1"));
            Assertions.assertTrue(query.contains("sequenceNumber=77"));
            Assertions.assertTrue(query.contains("piInttraCompanyId=INTTRA-123"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    public void testPostPartnerIntegrationSubscriptionRequest_false() throws Exception {
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/booking/outbound/partnerintegration", exchange -> {
            byte[] resp = "false".getBytes();
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(resp); }
        });
        server.start();
        int port = server.getAddress().getPort();
        try (MockedStatic<com.inttra.mercury.partnerintegration.Utils> utilsMock = Mockito.mockStatic(com.inttra.mercury.partnerintegration.Utils.class)) {
            utilsMock.when(com.inttra.mercury.partnerintegration.Utils::getBookingServiceUri)
                    .thenReturn("http://127.0.0.1:" + port);

            Authorizer authorizer = Mockito.mock(Authorizer.class, Mockito.RETURNS_DEEP_STUBS);
            Mockito.when(authorizer.getToken().getTokenType()).thenReturn("Bearer");
            Mockito.when(authorizer.getToken().getAccessToken()).thenReturn("pi-token");
            TestLogger logger = new TestLogger();

            OutboundService svc = new OutboundService(authorizer, logger);
            boolean result = svc.postPartnerIntegrationSubscriptionRequest("BID-2", "88", "INTTRA-987");
            Assertions.assertFalse(result);
        } finally {
            server.stop(0);
        }
    }
}
