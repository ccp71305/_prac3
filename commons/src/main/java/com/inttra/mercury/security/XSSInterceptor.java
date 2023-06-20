package com.inttra.mercury.security;

import lombok.extern.slf4j.Slf4j;

import javax.annotation.Priority;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.container.PreMatching;
import javax.ws.rs.ext.Provider;
import javax.ws.rs.ext.ReaderInterceptor;
import javax.ws.rs.ext.ReaderInterceptorContext;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@Provider
@PreMatching
@Priority(91)
@Slf4j
public class XSSInterceptor implements ReaderInterceptor {
    @Override
    public Object aroundReadFrom(ReaderInterceptorContext readerInterceptorContext) throws IOException, WebApplicationException {
        try(InputStream inputStream = readerInterceptorContext.getInputStream()) {
            String requestBody = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

            if(XSSUtils.matchedXSSPattern(requestBody)) {
                throw new IllegalArgumentException("XSS Pattern Matched in payload. Please check the request");
            }
            readerInterceptorContext.setInputStream(new ByteArrayInputStream(requestBody.getBytes(StandardCharsets.UTF_8)));
        }
        return  readerInterceptorContext.proceed();
    }
}
