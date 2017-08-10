package com.inttra.mercury.log;

import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;
import javax.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;
import org.glassfish.jersey.message.internal.ReaderWriter;

/**
 * Console log appender for logging request and response data to the console
 *
 */
@Slf4j
public class MercuryRequestConsoleLogAppender {

    private StringBuilder buffer;

    public void appendToBuffer(String elementName, String elementLine) {
        buffer.append(elementName).append(" -> ").append(elementLine).append("\n");
    }

    public void appendToLog() {
        log.debug(getFormattedMessage(buffer.toString()));
    }

    public String getFormattedMessage(String logMessage) {
        return "[" + logMessage + "]\n";
    }

    public void initializeBuffer(String loggerName) {
        buffer = new StringBuilder(256);
        buffer.setLength(0);
        buffer.append("\n");
        buffer.append(loggerName);
        buffer.append("\n");
    }

    public void appendHeaders(String elementName, MultivaluedMap<String, String> headers) {
        if (headers != null && !headers.isEmpty()) {
            headers.entrySet().stream().forEach((Map.Entry<String, List<String>> headerEntry) -> {
                appendToBuffer(elementName, headerEntry.getKey() + "=" + headerEntry.getValue());
            });
        }
    }

    public void appendObjectHeaders(String elementName, MultivaluedMap<String, Object> headers) {
        if (headers != null && !headers.isEmpty()) {
            headers.entrySet().stream().forEach((Map.Entry<String, List<Object>> headerEntry) -> {
                appendToBuffer(elementName, headerEntry.getKey() + "=" + headerEntry.getValue());
            });
        }
    }

    public void appendObjectPayload(String elementName, Object entity) {
        if (entity == null) {
            appendToBuffer(elementName, "Empty");
        } else {
            appendToBuffer(elementName, entity.toString());
        }
    }

    public byte[] appendRequestEntity(String elementName, InputStream entityStream,
            ByteArrayOutputStream byteArrayOutputStream)
            throws IOException {
        byte[] requestEntity;
        try (BufferedInputStream bufferedInputStream = new BufferedInputStream(entityStream)) {
            ReaderWriter.writeTo(bufferedInputStream, byteArrayOutputStream);
            requestEntity = buildRequestEntityString(elementName, byteArrayOutputStream);
        }
        return requestEntity;
    }

    private byte[] buildRequestEntityString(String elementName,
            ByteArrayOutputStream byteArrayOutputStream) {
        final StringBuilder stringBuilder = new StringBuilder();
        byte[] requestEntity = byteArrayOutputStream.toByteArray();
        if (requestEntity.length == 0) {
            stringBuilder.append("Emtpy Payload");
        } else {
            stringBuilder.append(new String(requestEntity));
        }
        appendToBuffer(elementName, stringBuilder.toString());
        return requestEntity;
    }
}
