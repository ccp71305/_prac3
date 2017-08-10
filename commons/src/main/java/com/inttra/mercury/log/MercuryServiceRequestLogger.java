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
public class MercuryServiceRequestLogger {

    private final MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender;

    public MercuryServiceRequestLogger(
            MercuryRequestConsoleLogAppender mercuryRequestConsoleLogAppender) {
        this.mercuryRequestConsoleLogAppender = mercuryRequestConsoleLogAppender;
    }

    public void logRequest(ContainerRequestContext containerRequestContext) {
        if (containerRequestContext != null) {
            mercuryRequestConsoleLogAppender.initializeBuffer(MercuryServiceRequestLogger.class.
                    getSimpleName());
            extractRequestAttributesToBuffer(containerRequestContext);
            extractRequestHeadersToBuffer(containerRequestContext.getHeaders());
            try {
                extractRequestPayloadToBuffer(containerRequestContext);
            } catch (IOException ex) {
                mercuryRequestConsoleLogAppender.appendToBuffer("Exception", ex.getMessage());
            }
            mercuryRequestConsoleLogAppender.appendToLog();
        }
    }

    public void logResponse(ContainerResponseContext containerResponseContext) {
        if (containerResponseContext != null) {
            mercuryRequestConsoleLogAppender.initializeBuffer(MercuryServiceRequestLogger.class.
                    getSimpleName());
            extractResponseAttributesToBuffer(containerResponseContext);
            extractResponseHeadersToBuffer(containerResponseContext.getHeaders());
            extractResponsePayloadToBuffer(containerResponseContext.getEntity());
            mercuryRequestConsoleLogAppender.appendToLog();
        }
    }

    private void extractRequestAttributesToBuffer(ContainerRequestContext request) {
        if (request != null) {
            mercuryRequestConsoleLogAppender.appendToBuffer("Method", request.getMethod() != null ?
                    request.getMethod() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Language", request.getLanguage() !=
                    null ? request.getLanguage().toString() : null);
            UriInfo uriInfo = request.getUriInfo();
            if (uriInfo != null) {
                mercuryRequestConsoleLogAppender.appendToBuffer("URI path", uriInfo.getPath() !=
                        null ? uriInfo.getPath() : null);
                mercuryRequestConsoleLogAppender.appendToBuffer("URI query parameters", uriInfo.
                        getQueryParameters() != null ? uriInfo.getQueryParameters().toString() :
                                null);
            }
            mercuryRequestConsoleLogAppender.appendToBuffer("Media type", request.getMediaType() !=
                    null ? request.getMediaType().toString() : null);
        }
    }

    private void extractResponseAttributesToBuffer(ContainerResponseContext response) {
        if (response != null) {
            mercuryRequestConsoleLogAppender.appendToBuffer("Language",
                    response.getLanguage() != null ? response.getLanguage().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Allowed methods",
                    response.getAllowedMethods() != null ? response.getAllowedMethods().toString() :
                    null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Media type",
                    response.getMediaType() != null ? response.getMediaType().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Location",
                    response.getLocation() != null ? response.getLocation().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Status info",
                    response.getStatusInfo() != null ? response.getStatusInfo().toString() : null);
            mercuryRequestConsoleLogAppender.appendToBuffer("Links",
                    response.getLinks() != null ? response.getLinks().toString() : null);
        }
    }

    private void extractRequestHeadersToBuffer(MultivaluedMap<String, String> headers) {
        mercuryRequestConsoleLogAppender.appendHeaders("Header", headers);
    }

    private void extractResponseHeadersToBuffer(MultivaluedMap<String, Object> headers) {
        mercuryRequestConsoleLogAppender.appendObjectHeaders("Header", headers);
    }

    private void extractRequestPayloadToBuffer(ContainerRequestContext containerRequestContext)
            throws IOException {
        handleInputStreamPayload(containerRequestContext);
    }

    private void extractResponsePayloadToBuffer(Object entity) {
        mercuryRequestConsoleLogAppender.appendObjectPayload("Payload", entity);
    }

    public void handleInputStreamPayload(ContainerRequestContext containerRequestContext) throws
            IOException {
        if (containerRequestContext != null) {
            try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
                byte[] requestEntity = mercuryRequestConsoleLogAppender.appendRequestEntity(
                        "Payload", containerRequestContext.getEntityStream(), byteArrayOutputStream);
                containerRequestContext.setEntityStream(new ByteArrayInputStream(requestEntity));
            }
        }
    }
}
