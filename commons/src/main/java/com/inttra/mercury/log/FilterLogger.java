package com.inttra.mercury.log;

import com.inttra.mercury.resources.util.HttpHeaderEnum;
import org.glassfish.jersey.message.internal.ReaderWriter;

import javax.ws.rs.core.MultivaluedMap;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Map;

public class FilterLogger {
    protected final String MDC_ID = MDC_TAG.ID.getValue();
    protected final String xRequestId = HttpHeaderEnum.X_REQUEST_ID.getAttribute();

    protected final static char START_GROUP_CHAR = '[';
    protected final static char END_GROUP_CHAR = ']';
    protected final StringBuilder buffer = new StringBuilder(256);

    protected void appendMapOfObjects(String elementName, MultivaluedMap<String, Object> headers) {
        if (headers != null) {
            buffer.append(elementName).append(":").append(START_GROUP_CHAR);
            headers.entrySet().stream().forEach((Map.Entry<String, List<Object>> headerEntry) -> {
                buffer.append( headerEntry.getKey())
                        .append("=")
                        .append(headerEntry.getValue())
                        .append(", ");
            });
            buffer.setLength(buffer.length()-1);
            buffer.append(END_GROUP_CHAR).append(", ");
        }
    }

    protected void appendMapOfStrings(String elementName,MultivaluedMap<String, String> headers) {
        if (headers != null) {
            buffer.append(elementName).append(":").append(START_GROUP_CHAR);
            headers.entrySet().stream().forEach((Map.Entry<String, List<String>> headerEntry) -> {
                buffer.append( headerEntry.getKey())
                        .append("=")
                        .append(headerEntry.getValue())
                        .append(", ");
            });
            buffer.setLength(buffer.length()-1);
            buffer.append(END_GROUP_CHAR).append(", ");
        }
    }

    protected byte[] appendEntity(String elementName,
                                  InputStream entityStream,
                                  ByteArrayOutputStream byteArrayOutputStream)
            throws IOException {
        byte[] responseEntity;
        try (BufferedInputStream bufferedInputStream = new BufferedInputStream(entityStream)) {
            ReaderWriter.writeTo(bufferedInputStream, byteArrayOutputStream);
            responseEntity = buildEntityString(elementName, byteArrayOutputStream);
        }
        return responseEntity;
    }

    protected byte[] buildEntityString(String elementName,
                                       ByteArrayOutputStream byteArrayOutputStream) {
        final StringBuilder stringBuilder = new StringBuilder();
        byte[] entity = byteArrayOutputStream.toByteArray();
        if (entity.length == 0) {
            stringBuilder.append("Emtpy Payload");
        } else {
            stringBuilder.append(new String(entity));
        }
        appendStringToBuffer(elementName, stringBuilder.toString());
        return entity;
    }

    protected void appendStringToBuffer(String elementName, String elementLine) {
        buffer.append(elementName)
                .append(":")
                .append(elementLine)
                .append(", ");
    }

    protected void appendObjectToBuffer(String elementName, Object object) {
        if (object == null) {
            appendStringToBuffer(elementName,null);
        } else {
            appendStringToBuffer(elementName,object.toString() );
        }
    }

}
