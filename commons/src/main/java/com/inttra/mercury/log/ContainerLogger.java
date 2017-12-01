package com.inttra.mercury.log;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.core.UriInfo;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicLong;

public class ContainerLogger extends FilterLogger {
    private final static AtomicLong cl_id = new AtomicLong(0);

    public ContainerLogger() {
        cl_id.incrementAndGet();
    }
    /**
     * Method for creating a simplied request log message
     * @param containerRequestContext
     * @return - String containing specific request details
     */
    public String createSimpleRequestLogMessage(ContainerRequestContext containerRequestContext) {
        initBuffer();
        if (containerRequestContext != null) {
            startGroup("request:");
            extractRequestURI(containerRequestContext);
            endGroup();
        }
        return buffer.toString();
    }

    /**
     * Method for creating a detailed request log message
     * @param containerRequestContext - Container context
     * @return - String containing specific request details
     */
    public String createDetailedRequestLogMessage(ContainerRequestContext containerRequestContext) {
        initBuffer();
        if (containerRequestContext != null) {
            startGroup("request:");
            extractRequestURIDetails(containerRequestContext);
            extractRequestAttributes(containerRequestContext);
            extractRequestHeaders(containerRequestContext);
            extractRequestPayload(containerRequestContext);
            endGroup();
        }
        return buffer.toString();
    }

    private void initBuffer() {
        buffer.setLength(0);
        buffer.append("\ncl_id:").append(cl_id.get()).append("\t");
    }

    private void startGroup(String title) {
        buffer.append(title).append(START_GROUP_CHAR);
    }

    private void endGroup() {
        buffer.setLength(buffer.length()-1);
        buffer.append(END_GROUP_CHAR);
    }

    private void extractRequestAttributes(ContainerRequestContext request) {
        appendStringToBuffer("Method", request.getMethod());
        appendObjectToBuffer("Language", request.getLanguage());
        appendObjectToBuffer( "Media type", request.getMediaType());
        appendObjectToBuffer("Cookies",request.getCookies());
    }

    private void extractRequestURI(ContainerRequestContext request) {
        UriInfo uriInfo = request.getUriInfo();
        if (uriInfo != null) {
            appendObjectToBuffer("URI", uriInfo.getRequestUri());
        }
    }

    private void extractRequestURIDetails(ContainerRequestContext request) {
        UriInfo uriInfo = request.getUriInfo();
        if (uriInfo != null) {
            appendObjectToBuffer("URI base", uriInfo.getBaseUri());
            appendStringToBuffer("URI path", uriInfo.getPath());
            appendObjectToBuffer("URI query parameters", uriInfo.getQueryParameters());
        }
    }

    private void extractRequestHeaders(ContainerRequestContext request) {
        appendMapOfStrings( "Header", request.getHeaders());
    }

    private void extractRequestPayload(ContainerRequestContext containerRequestContext) {
        try (ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream()) {
            byte[] requestEntity = appendEntity(
                    "Payload", containerRequestContext.getEntityStream(), byteArrayOutputStream);
            containerRequestContext.setEntityStream(new ByteArrayInputStream(requestEntity));
        } catch (IOException ex) {
            appendStringToBuffer("Exception", ex.getMessage());
        }
    }

    /**
     * Create a simplied log message for container responses
     * @param containerRequestContext - Original request
     * @param containerResponseContext - Response to that request
     * @return - String containing specific request/response information
     */
    public String createSimpleResponseLogMessage(ContainerRequestContext containerRequestContext,
                                                 ContainerResponseContext containerResponseContext) {
        initBuffer();
        if (containerResponseContext != null) {
            startGroup("response:");
            extractResponseStatus(containerResponseContext);
            endGroup();
        }
        return buffer.toString();
    }

    /**
     * Build log message from client response and request payload
     * @param containerRequestContext - Containers request context
     * @param containerResponseContext - Containers response context
     * @return - String containing specific request/response information
     */
    public String createDetailedResponseLogMessage(ContainerRequestContext containerRequestContext,
                                                   ContainerResponseContext containerResponseContext) {
        initBuffer();
        if (containerResponseContext != null) {
            startGroup("response:");
            extractResponseStatus(containerResponseContext);
            extractResponseAttributes(containerResponseContext);
            extractResponseHeaders(containerResponseContext);
            extractResponsePayload(containerResponseContext);
            endGroup();
        }
        return buffer.toString();
    }

    private void extractResponseStatus(ContainerResponseContext response) {
        appendObjectToBuffer("Status", response.getStatus());
    }

    private void extractResponseAttributes(ContainerResponseContext response) {
        appendObjectToBuffer("Language", response.getLanguage());
        appendObjectToBuffer("Allowed methods", response.getAllowedMethods());
        appendObjectToBuffer("Media type", response.getMediaType());
        appendObjectToBuffer("Location type", response.getLocation());
        appendObjectToBuffer("Links", response.getLinks());
    }

    private void extractResponseHeaders(ContainerResponseContext response) {
        appendMapOfObjects( "Header", response.getHeaders());
    }

    private void extractResponsePayload(ContainerResponseContext response) {
        appendObjectToBuffer( "Payload", response.getEntity());
    }

}
