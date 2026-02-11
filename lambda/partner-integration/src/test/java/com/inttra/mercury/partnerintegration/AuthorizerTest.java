package com.inttra.mercury.partnerintegration;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.concurrent.atomic.AtomicInteger;

public class AuthorizerTest {

    @Test
    public void testGetToken_fetchesAndCaches() throws Exception {
        AtomicInteger hits = new AtomicInteger(0);
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/auth", exchange -> {
            hits.incrementAndGet();
            java.time.format.DateTimeFormatter fmt = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            String now = java.time.LocalDateTime.now(java.time.ZoneOffset.UTC).format(fmt);
            String body = "{\n" +
                        "  \"client_id\": \"cid\",\n" +
                        "  \"user_id\": 1,\n" +
                        "  \"access_token\": \"abc123\",\n" +
                        "  \"token_type\": \"Bearer\",\n" +
                        "  \"grant_type\": \"client_credentials\",\n" +
                        "  \"scope\": \"pi\",\n" +
                "  \"token_expiry_type\": \"InactivityTimeout\",\n" +
                        "  \"token_ttl\": 3600,\n" +
                "  \"tokenGeneratedUtc\": \"" + now + "\",\n" +
                "  \"tokenLastAccessUtc\": \"" + now + "\"\n" +
                        "}";
            byte[] resp = body.getBytes();
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(resp); }
        });
        server.start();
        int port = server.getAddress().getPort();
        try {
            Authorizer auth = new Authorizer("http://127.0.0.1:" + port + "/auth", "cid", "secret");
            Token t1 = auth.getToken();
            Assertions.assertEquals("abc123", t1.getAccessToken());
            // Second call should reuse cached valid token; no additional hit
            Token t2 = auth.getToken();
            Assertions.assertSame(t1, t2);
            Assertions.assertEquals(1, hits.get());
        } finally {
            server.stop(0);
        }
    }

    @Test
    public void testGetToken_invalidJsonThrows() throws Exception {
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/auth", exchange -> {
            byte[] resp = "not-json".getBytes();
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(resp); }
        });
        server.start();
        int port = server.getAddress().getPort();
        try {
            Authorizer auth = new Authorizer("http://127.0.0.1:" + port + "/auth", "cid", "secret");
            try {
                auth.getToken();
                Assertions.fail("Expected exception due to invalid JSON");
            } catch (Exception expected) {
                // expected
            }
        } finally {
            server.stop(0);
        }
    }

    @Test
    public void testGetToken_expiredTriggersRefresh() throws Exception {
        AtomicInteger hits = new AtomicInteger(0);
        com.sun.net.httpserver.HttpServer server = com.sun.net.httpserver.HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/auth", exchange -> {
            hits.incrementAndGet();
            // Fixed timeout token already expired: generated far in the past
            String body = "{\n" +
                        "  \"client_id\": \"cid\",\n" +
                        "  \"user_id\": 1,\n" +
                        "  \"access_token\": \"expired-token\",\n" +
                        "  \"token_type\": \"Bearer\",\n" +
                        "  \"grant_type\": \"client_credentials\",\n" +
                        "  \"scope\": \"pi\",\n" +
                        "  \"token_expiry_type\": \"FixedTimeout\",\n" +
                        "  \"token_ttl\": 1,\n" +
                        "  \"tokenGeneratedUtc\": \"2000-01-01 00:00:00\"\n" +
                        "}";
            byte[] resp = body.getBytes();
            exchange.sendResponseHeaders(200, resp.length);
            try (OutputStream os = exchange.getResponseBody()) { os.write(resp); }
        });
        server.start();
        int port = server.getAddress().getPort();
        try {
            Authorizer auth = new Authorizer("http://127.0.0.1:" + port + "/auth", "cid", "secret");
            // First call fetches expired token; second call should refresh since !isValid
            try { auth.getToken(); } catch (Exception ignore) { /* parsing may work but token invalid */ }
            try { auth.getToken(); } catch (Exception ignore) { }
            Assertions.assertTrue(hits.get() >= 2, "Expected at least 2 fetch attempts");
        } finally {
            server.stop(0);
        }
    }
}
