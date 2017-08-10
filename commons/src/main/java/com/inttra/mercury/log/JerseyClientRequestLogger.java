package com.inttra.mercury.log;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URI;
import javax.ws.rs.client.ClientRequestContext;
import javax.ws.rs.client.ClientResponseContext;
import javax.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

/**
 * This class is responsible for organizing what should be logged for a jersey client request and
 * response
 *
 */
@Slf4j
public class JerseyClientRequestLogger {

    private final MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender;

    public JerseyClientRequestLogger(
            MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        this.mercuryRequestConsoleLogAppender = mercuryRequestConsoleLogAppender;
    }

    public void logRequest(ClientRequestContext clientRequestContext) {
        if (clientRequestContext != null) {
            mercuryRequestConsoleLogAppender.initializeBuffer(JerseyClientRequestLogger.class.
                    getSimpleName());
            extractRequestAttributesToBuffer(clientRequestContext);
            extractRequestHeadersToBuffer(clientRequestContext.getHeaders());
            extractRequestPayloadToBuffer(clientRequestContext.getEntity());
            mercuryRequestConsoleLogAppender.appendToLog();
        }
    }

    public void logResponse(ClientResponseContext clientResponseContext) {
        if (clientResponseContext != null) {
            mercuryRequestConsoleLogAppender.initializeBuffer(JerseyClientRequestLogger.class.
                    getSimpleName());
            extractResponseAttributesToBuffer(clientResponseContext);
            extractResponseHeadersToBuffer(clientResponseContext.getHeaders());
            try {
                extractResponsePayloadToBuffer(clientResponseContext);
            } catch (IOException ex) {
                mercuryRequestConsoleLogAppender.appendToBuffer("Exception", ex.getMessage());
            }
            mercuryRequestConsoleLogAppender.appendToLog();
        }
    }

    private void extractRequestAttributesToBuffer(ClientRequestContext request) {
        if (request != null) {
            mercuryRequestConsoleLogAppender.appendToBuffer("Method", request.getMethod() != null ?
                    request.getMethod() : null);
            URI uri = request.getUri();
            if (uri != null) {
                mercuryRequestConsoleLogAppender.appendToBuffer("URI path", uri.getPath() != null ?
                        uri.getPath() : null);
                mercuryRequestConsoleLogAppender.appendToBuffer("URI query parameters", uri.
                        getQuery() != null ? uri.getQuery() : null);
                mercuryRequestConsoleLogAppender.appendToBuffer("URI user info",
                        uri.getUserInfo() != null ? uri.getUserInfo() : null);
            }
            mercuryRequestConsoleLogAppender.appendToBuffer("Media type", request.getMediaType() !=
                    null ? request.getMediaType().toString() : null);
        }
    }

    private void extractResponseAttributesToBuffer(ClientResponseContext response) {
        if (response != null) {
            mercuryRequestConsoleLogAppender.appendToBuffer("Language", response.getLanguage() !=
                    null ? response.getLanguage().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Allowed methods", response.
                    getAllowedMethods() != null ? response.getAllowedMethods().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Media type", response.getMediaType() !=
                    null ? response.getMediaType().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Location", response.getLocation() !=
                    null ? response.getLocation().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Status info",
                    response.getStatusInfo() != null ? response.getStatusInfo().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Links", response.getLinks() != null ?
                    response.getLinks().toString() : null);
        }
    }

    private void extractRequestHeadersToBuffer(MultivaluedMap<String, Object> headers) {
        mercuryRequestConsoleLogAppender.appendObjectHeaders("Header", headers);
    }

    private void extractResponseHeadersToBuffer(MultivaluedMap<String, String> headers) {
        mercuryRequestConsoleLogAppender.appendHeaders("Header", headers);
    }

    private void extractRequestPayloadToBuffer(Object entity) {
        mercuryRequestConsoleLogAppender.appendObjectPayload("Payload", entity);
    }

    private void extractResponsePayloadToBuffer(ClientResponseContext clientResponseContext) throws
            IOException {
        handleInputStreamPayload(clientResponseContext);
    }

    public void handleInputStreamPayload(ClientResponseContext clientResponseContext) throws
            IOException {
        if (clientResponseContext != null) {
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
                byte[] requestEntity = mercuryRequestConsoleLogAppender.appendRequestEntity(
                        "Payload", clientResponseContext.getEntityStream(), byteArrayOutputStream);
                clientResponseContext.setEntityStream(new ByteArrayInputStream(requestEntity));
            }
        }
    }
}
