package com.inttra.mercury.visibility.inbound.aws;

import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.Signer;
import org.apache.http.Header;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpException;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.RequestLine;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicHttpEntityEnclosingRequest;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpCoreContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.io.UnsupportedEncodingException;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;

@ExtendWith(MockitoExtension.class)
class AwsRequestSignerTest {

    @Mock
    Signer signer;
    @Mock
    AWSCredentialsProvider awsCredentialsProvider;

    HttpRequest request;
    @Mock
    HttpContext httpContext;
    @Mock
    RequestLine requestLine;
    @Mock
    HttpHost host;

    HttpEntityEnclosingRequest entityEnclosingRequest;

    AwsRequestSigner awsRequestSigner;

    @BeforeEach
    void setUp() throws UnsupportedEncodingException {
        entityEnclosingRequest = new BasicHttpEntityEnclosingRequest(requestLine);
        entityEnclosingRequest.setEntity(new StringEntity("test entity"));
        request = Mockito.spy(entityEnclosingRequest);
        awsRequestSigner = new AwsRequestSigner("something", signer, awsCredentialsProvider);
    }

    @Test
    void testProcess() throws HttpException, IOException {
        doReturn(requestLine).when(request).getRequestLine();
        doReturn("http://localhost:8080/test?arg1=arg&arg2=arg2").when(requestLine).getUri();
        Header[]  headers = new Header[5];
        headers[0] = new BasicHeader("Authorization", "Bearer something");
        headers[1] = new BasicHeader("Content-Type", "text/plain");
        headers[2] = new BasicHeader("Accept", "text/plain");
        headers[3] = new BasicHeader("Accept-Language", "en-US");
        headers[4] = new BasicHeader("Accept-Encoding", "gzip");
        doReturn(headers).when(request).getAllHeaders();
        doReturn(host).when(httpContext).getAttribute(eq(HttpCoreContext.HTTP_TARGET_HOST));
        doReturn("https://ap.inttra.com").when(host).toURI();
        awsRequestSigner.process(request, httpContext);
    }
}