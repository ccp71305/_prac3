package com.inttra.mercury.log;

import java.io.IOException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.core.MultivaluedMap;
import mockit.Mock;
import mockit.MockUp;

/**
 * Handles initialization of mock ups for the MercuryServiceRequestLoggerTest
 * class
 *
 */
public class MercuryServiceRequestLoggerMockUp {

    public void initializeLogRequestSuccessMockUp() {
        new MockUp<MercuryServiceRequestLogger>() {
            @Mock
            void extractRequestAttributesToBuffer(ContainerRequestContext request) {
            }

            @Mock
            void extractRequestHeadersToBuffer(MultivaluedMap<String, String> headers) {
            }

            @Mock
            void extractRequestPayloadToBuffer(ContainerRequestContext containerRequestContext) {
            }
        };
    }

    public void initializeLogRequestExceptionExtractPayloadMockUp() {
        new MockUp<MercuryServiceRequestLogger>() {
            @Mock
            void extractRequestAttributesToBuffer(ContainerRequestContext request) {
            }

            @Mock
            void extractRequestHeadersToBuffer(MultivaluedMap<String, String> headers) {
            }

            @Mock
            void extractRequestPayloadToBuffer(ContainerRequestContext containerRequestContext) throws IOException {
                throw new IOException();
            }
        };
    }

    public void initializeLogResponseSuccessMockUp() {
        new MockUp<MercuryServiceRequestLogger>() {
            @Mock
            void extractResponseAttributesToBuffer(ContainerResponseContext response) {
            }

            @Mock
            void extractResponseHeadersToBuffer(MultivaluedMap<String, Object> headers) {
            }

            @Mock
            void extractResponsePayloadToBuffer(Object entity) {
            }
        };
    }
}
