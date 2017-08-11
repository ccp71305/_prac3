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
public class JerseyClientRequestLogger extends MercuryRequestConsoleLogAppender {

    /**
     * This method takes a client request context object and logs detailed attributes from it,
     * including properties, headers, payload, request and service information
     *
     * @param clientRequestContext
     */
    public void logRequest(ClientRequestContext clientRequestContext) {
        if (clientRequestContext != null) {
            initializeBuffer(JerseyClientRequestLogger.class.
                    getSimpleName());
            extractRequestAttributesToBuffer(clientRequestContext);
            extractRequestHeadersToBuffer(clientRequestContext.getHeaders());
            extractRequestPayloadToBuffer(clientRequestContext.getEntity());
            appendToLog();
        }
    }

    /**
     * This method takes a client request context object and logs detailed attributes from it,
     * including properties, headers, payload, request and service information
     *
     * @param clientResponseContext
     */
    public void logResponse(ClientResponseContext clientResponseContext) {
        if (clientResponseContext != null) {
            initializeBuffer(JerseyClientRequestLogger.class.
                    getSimpleName());
            extractResponseAttributesToBuffer(clientResponseContext);
            extractResponseHeadersToBuffer(clientResponseContext.getHeaders());
            try {
                extractResponsePayloadToBuffer(clientResponseContext);
            } catch (IOException ex) {
                appendToBuffer("Exception", ex.getMessage());
            }
            appendToLog();
        }
    }

    /**
     * This method will append the entire buffer contents to the log
     */
    public void appendToLog() {
        log.debug(getFormattedMessage(buffer.toString()));
    }

    /**
     * This method is used to format log messages. Should be overridden for custom formats
     *
     * @param logMessage
     * @return
     */
    public String getFormattedMessage(String logMessage) {
        return "[" + logMessage + "]\n";
    }

    private void extractRequestAttributesToBuffer(ClientRequestContext request) {
        if (request != null) {
            appendToBuffer("Method", request.getMethod() != null ?
                    request.getMethod() : null);
            URI uri = request.getUri();
            if (uri != null) {
                appendToBuffer("URI path", uri.getPath() != null ?
                        uri.getPath() : null);
                appendToBuffer("URI query parameters", uri.
                        getQuery() != null ? uri.getQuery() : null);
                appendToBuffer("URI user info",
                        uri.getUserInfo() != null ? uri.getUserInfo() : null);
            }
            appendToBuffer("Media type", request.getMediaType() !=
                    null ? request.getMediaType().toString() : null);
        }
    }

    private void extractResponseAttributesToBuffer(ClientResponseContext response) {
        if (response != null) {
            appendToBuffer("Language", response.getLanguage() !=
                    null ? response.getLanguage().toString() : null);
            appendToBuffer("Allowed methods", response.
                    getAllowedMethods() != null ? response.getAllowedMethods().toString() : null);
            appendToBuffer("Media type", response.getMediaType() !=
                    null ? response.getMediaType().toString() : null);
            appendToBuffer("Location", response.getLocation() !=
                    null ? response.getLocation().toString() : null);
            appendToBuffer("Status info",
                    response.getStatusInfo() != null ? response.getStatusInfo().toString() : null);
            appendToBuffer("Links", response.getLinks() != null ?
                    response.getLinks().toString() : null);
        }
    }

    private void extractRequestHeadersToBuffer(MultivaluedMap<String, Object> headers) {
        appendMapOfObjects("Header", headers);
    }

    private void extractResponseHeadersToBuffer(MultivaluedMap<String, String> headers) {
        appendMapOfStrings("Header", headers);
    }

    private void extractRequestPayloadToBuffer(Object entity) {
        appendObjectPayload("Payload", entity);
    }

    private void extractResponsePayloadToBuffer(ClientResponseContext clientResponseContext) throws
            IOException {
        handleInputStreamPayload(clientResponseContext);
    }

    private void handleInputStreamPayload(ClientResponseContext clientResponseContext) throws
            IOException {
        if (clientResponseContext != null) {
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
                byte[] requestEntity = appendRequestEntity(
                        "Payload", clientResponseContext.getEntityStream(), byteArrayOutputStream);
                clientResponseContext.setEntityStream(new ByteArrayInputStream(requestEntity));
            }
        }
    }
}
