package com.inttra.mercury.log;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.UriInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * This class is responsible for organizing what should be logged for a mercury service request and
 * response
 *
 */
@Slf4j
public class MercuryServiceRequestLogger extends MercuryRequestConsoleLogAppender {

    /**
     * This method takes a container request context object and logs detailed attributes from it,
     * including properties, headers, payload, request and service information
     *
     * @param containerRequestContext
     */
    public void logRequest(ContainerRequestContext containerRequestContext) {
        if (containerRequestContext != null) {
            initializeBuffer(MercuryServiceRequestLogger.class.
                    getSimpleName());
            extractRequestAttributesToBuffer(containerRequestContext);
            extractRequestHeadersToBuffer(containerRequestContext.getHeaders());
            try {
                extractRequestPayloadToBuffer(containerRequestContext);
            } catch (IOException ex) {
                appendToBuffer("Exception", ex.getMessage());
            }
            appendToLog();
        }
    }

    /**
     * This method takes a container response context object and logs detailed attributes from it,
     * including properties, headers, payload, request and service information
     *
     * @param containerResponseContext
     */
    public void logResponse(ContainerResponseContext containerResponseContext) {
        if (containerResponseContext != null) {
            initializeBuffer(MercuryServiceRequestLogger.class.
                    getSimpleName());
            extractResponseAttributesToBuffer(containerResponseContext);
            extractResponseHeadersToBuffer(containerResponseContext.getHeaders());
            extractResponsePayloadToBuffer(containerResponseContext.getEntity());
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

    private void extractRequestAttributesToBuffer(ContainerRequestContext request) {
        if (request != null) {
            appendToBuffer("Method", request.getMethod() != null ?
                    request.getMethod() : null);
            appendToBuffer("Language", request.getLanguage() !=
                    null ? request.getLanguage().toString() : null);
            UriInfo uriInfo = request.getUriInfo();
            if (uriInfo != null) {
                appendToBuffer("URI path", uriInfo.getPath() !=
                        null ? uriInfo.getPath() : null);
                appendToBuffer("URI query parameters", uriInfo.
                        getQueryParameters() != null ? uriInfo.getQueryParameters().toString() :
                                null);
            }
            appendToBuffer("Media type", request.getMediaType() !=
                    null ? request.getMediaType().toString() : null);
        }
    }

    private void extractResponseAttributesToBuffer(ContainerResponseContext response) {
        if (response != null) {
            appendToBuffer("Language",
                    response.getLanguage() != null ? response.getLanguage().toString() : null);
            appendToBuffer("Allowed methods",
                    response.getAllowedMethods() != null ? response.getAllowedMethods().toString() :
                    null);
            appendToBuffer("Media type",
                    response.getMediaType() != null ? response.getMediaType().toString() : null);
            appendToBuffer("Location",
                    response.getLocation() != null ? response.getLocation().toString() : null);
            appendToBuffer("Status info",
                    response.getStatusInfo() != null ? response.getStatusInfo().toString() : null);
            appendToBuffer("Links",
                    response.getLinks() != null ? response.getLinks().toString() : null);
        }
    }

    private void extractRequestHeadersToBuffer(MultivaluedMap<String, String> headers) {
        appendMapOfStrings("Header", headers);
    }

    private void extractResponseHeadersToBuffer(MultivaluedMap<String, Object> headers) {
        appendMapOfObjects("Header", headers);
    }

    private void extractRequestPayloadToBuffer(ContainerRequestContext containerRequestContext)
            throws IOException {
        handleInputStreamPayload(containerRequestContext);
    }

    private void extractResponsePayloadToBuffer(Object entity) {
        appendObjectPayload("Payload", entity);
    }

    private void handleInputStreamPayload(ContainerRequestContext containerRequestContext) throws
            IOException {
        if (containerRequestContext != null) {
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
                byte[] requestEntity = appendRequestEntity(
                        "Payload", containerRequestContext.getEntityStream(), byteArrayOutputStream);
                containerRequestContext.setEntityStream(new ByteArrayInputStream(requestEntity));
            }
        }
    }
}
