package com.inttra.mercury.oceanschedules.process.loader.module;

import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpRequest;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.protocol.HttpContext;

import java.io.IOException;

@Slf4j
public class JestClientRetryHandler implements HttpRequestRetryHandler {


    private int maxRetries;

    public JestClientRetryHandler(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    @Override
    public boolean retryRequest(IOException exception, int count, HttpContext httpContext) {
        HttpClientContext httpClientContext = HttpClientContext.adapt(httpContext);
        HttpRequest request = httpClientContext.getRequest();
        if (count <= maxRetries) {
            log.warn(String.format("Retry %d/%d for %s", count, maxRetries, request.getRequestLine()));
            sleep(1000 * (long)Math.pow(2, count - 1));
            return true;
        }
        else {
            log.error(String.format("%s failed after %d retries: %s", request.getRequestLine(), count, exception.getMessage()), exception);
            return false;
        }
    }

    private void sleep(long delay) {
        try {
            Thread.sleep(delay);
        }
        catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }
}
