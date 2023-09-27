package com.inttra.mercury.oceanschedules.portpair.generator.interceptor;

import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.protocol.HttpContext;

import java.io.IOException;

public class ElasticRequestInterceptor  implements HttpRequestInterceptor {
    @Override
    public void process(HttpRequest httpRequest, HttpContext httpContext) throws HttpException, IOException {
        if(httpRequest.getRequestLine().getMethod().equals("GET") ||  httpRequest.getRequestLine().getMethod().equals("DELETE")){
            httpRequest.removeHeaders("Content-Length");
        }
    }
}
