package com.inttra.mercury.log;

import java.io.IOException;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientResponseContext;
import javax.ws.rs.core.MultivaluedMap;
import mockit.Mock;
import mockit.MockUp;

/**
 * Handles initialization of mock ups for the JerseyClientRequestLoggerTest
 * class
 *
 */
public class JerseyClientRequestLoggerMockUp {

    public void initializeLogRequestSuccessMockUp() {
        new MockUp<JerseyClientRequestLogger>() {
            @Mock
            void extractRequestAttributesToBuffer(ClientRequestContext request) {
            }

            @Mock
            void extractRequestHeadersToBuffer(MultivaluedMap<String, Object> headers) {
            }

            @Mock
            void extractRequestPayloadToBuffer(Object entity) {
            }
        };
    }

    public void initializeLogResponseSuccessMockUp() {
        new MockUp<JerseyClientRequestLogger>() {
            @Mock
            void extractResponseAttributesToBuffer(ClientResponseContext response) {
            }

            @Mock
            void extractResponseHeadersToBuffer(MultivaluedMap<String, String> headers) {
            }

            @Mock
            void extractResponsePayloadToBuffer(ClientResponseContext clientResponseContext) throws IOException {
            }
        };
    }
}
