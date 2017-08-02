package com.inttra.mercury.log;

import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.spi.AppenderAttachableImpl;
import java.io.BufferedInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Enumeration;
import java.util.TimeZone;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.server.Request;
import org.eclipse.jetty.server.Response;
import org.eclipse.jetty.server.Slf4jRequestLog;
import org.glassfish.jersey.message.internal.ReaderWriter;

/**
 * This class configures the logging of incoming api requests to the jetty
 * instance
 *
 */
@Slf4j
public class MercuryHttpRequestLog extends Slf4jRequestLog {

    private final ThreadLocal<StringBuilder> threadLocalBuffer = new ThreadLocal<StringBuilder>() {
        @Override
        protected StringBuilder initialValue() {
            return new StringBuilder(256);
        }
    };

    public MercuryHttpRequestLog(AppenderAttachableImpl<ILoggingEvent> appenders,
            TimeZone timeZone) {
        super.setLogTimeZone(timeZone.toString());
    }

    @Override
    public void log(Request request, Response response) {
        StringBuilder buffer = threadLocalBuffer.get();
        buffer.setLength(0);
        appendRequestAttributesToBuffer(buffer, request);
        appendHeadersToBuffer(request, buffer);
        try {
            extractPayload(request, buffer);
            write(buffer.toString());
        } catch (IOException ex) {
            log.error("Error logging request -> " + ex);
        }
    }

    private void appendRequestAttributesToBuffer(StringBuilder buffer, Request request) {
        buffer.append(request.getServerName()).append('\n');
        buffer.append(request.getCookies()).append('\n');
        buffer.append(request.getMethod()).append('\n');
    }

    private void appendHeadersToBuffer(Request request, StringBuilder buffer) {
        Enumeration<String> headers = request.getHeaderNames();
        while (headers.hasMoreElements()) {
            String header = headers.nextElement();
            buffer.append(header).append('=')
                    .append(request.getHeader(header)).append('\n');
        }
    }

    private void extractPayload(Request request, StringBuilder buffer) throws IOException {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        BufferedInputStream bufferedInputStream = new BufferedInputStream(request.getInputStream());
        bufferedInputStream.mark(0);
        ReaderWriter.writeTo(bufferedInputStream, byteArrayOutputStream);
        appendPayloadToBuffer(byteArrayOutputStream, buffer);
        bufferedInputStream.reset();
    }

    private void appendPayloadToBuffer(ByteArrayOutputStream byteArrayOutputStream, StringBuilder buffer) {
        final StringBuilder stringBuilder = new StringBuilder();
        byte[] requestEntity = byteArrayOutputStream.toByteArray();
        if (requestEntity.length == 0) {
            stringBuilder.append("").append("\n");
        } else {
            stringBuilder.append(new String(requestEntity)).append("\n");
        }
        buffer.append(stringBuilder.toString());
    }
}
