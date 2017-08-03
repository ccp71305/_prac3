package com.inttra.mercury.log;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map.Entry;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.core.MultivaluedMap;
import org.glassfish.jersey.message.internal.ReaderWriter;

/**
 *
 *
 */
public class MercuryHttpRequestLogAppender {

    public static void extractRequestAttributesToBuffer(ContainerRequestContext request, StringBuilder buffer) {
        appendToBuffer(buffer, request.getMethod());
        appendToBuffer(buffer, request.getLanguage().toString());
        appendToBuffer(buffer, request.getUriInfo().toString());
        appendToBuffer(buffer, request.getMediaType().toString());
    }

    public static void extractResponseAttributesToBuffer(ContainerResponseContext response, StringBuilder buffer) {
        appendToBuffer(buffer, response.getLanguage().toString());
        appendToBuffer(buffer, response.getAllowedMethods().toString());
        appendToBuffer(buffer, response.getMediaType().toString());
        appendToBuffer(buffer, response.getLocation().toString());
        appendToBuffer(buffer, response.getStatusInfo().toString());
        appendToBuffer(buffer, response.getLinks().toString());
    }

    public static void extractRequestHeadersToBuffer(MultivaluedMap<String, String> headers, StringBuilder buffer) {
        if (headers != null && !headers.isEmpty()) {
            headers.entrySet().stream().forEach((Entry<String, List<String>> headerEntry) -> {
                appendToBuffer(buffer, headerEntry.getKey() + "=" + headerEntry.getValue());
            });
        }
    }

    public static void extractResponseHeadersToBuffer(MultivaluedMap<String, Object> headers, StringBuilder buffer) {
        if (headers != null && !headers.isEmpty()) {
            headers.entrySet().stream().forEach((Entry<String, List<Object>> headerEntry) -> {
                appendToBuffer(buffer, headerEntry.getKey() + "=" + headerEntry.getValue());
            });
        }
    }

    public static void extractRequestPayloadToBuffer(InputStream entityInputStream, StringBuilder buffer) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        BufferedInputStream bufferedInputStream = new BufferedInputStream(entityInputStream);
        bufferedInputStream.mark(0);
        ReaderWriter.writeTo(bufferedInputStream, byteArrayOutputStream);
        appendRequestPayloadToBuffer(byteArrayOutputStream, buffer);
        bufferedInputStream.reset();
    }

    public static void extractResponsePayloadToBuffer(Object entity, StringBuilder buffer) {
        final StringBuilder stringBuilder = new StringBuilder();
        if (entity == null) {
            stringBuilder.append("Emtpy Payload");
        } else {
            stringBuilder.append("Payload -> ").append("\n");
            stringBuilder.append(entity.toString());
        }
        appendToBuffer(buffer, stringBuilder.toString());
    }

    private static void appendRequestPayloadToBuffer(ByteArrayOutputStream byteArrayOutputStream, StringBuilder buffer) {
        final StringBuilder stringBuilder = new StringBuilder();
        byte[] requestEntity = byteArrayOutputStream.toByteArray();
        if (requestEntity.length == 0) {
            stringBuilder.append("Emtpy Payload");
        } else {
            stringBuilder.append("Payload -> ").append("\n");
            stringBuilder.append(new String(requestEntity));
        }
        appendToBuffer(buffer, stringBuilder.toString());
    }

    public static void appendToBuffer(StringBuilder buffer, String elementLine) {
        buffer.append("[").append(elementLine).append("]").append("\n");
    }
}
