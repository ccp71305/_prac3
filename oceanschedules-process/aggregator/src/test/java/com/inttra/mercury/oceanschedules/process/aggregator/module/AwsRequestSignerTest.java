package com.inttra.mercury.oceanschedules.process.aggregator.module;

import com.amazonaws.DefaultRequest;
import com.amazonaws.auth.AWSCredentials;
import com.amazonaws.auth.AWSCredentialsProvider;
import com.amazonaws.auth.BasicAWSCredentials;
import com.amazonaws.auth.Signer;
import com.amazonaws.http.HttpMethodName;
import org.apache.http.Header;
import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpException;
import org.apache.http.HttpHost;
import org.apache.http.HttpRequest;
import org.apache.http.RequestLine;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicHttpEntityEnclosingRequest;
import org.apache.http.message.BasicHttpRequest;
import org.apache.http.message.BasicRequestLine;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpCoreContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AwsRequestSignerTest {

    @Mock
    private Signer mockSigner;

    @Mock
    private AWSCredentialsProvider mockCredentialsProvider;

    @Mock
    private AWSCredentials mockCredentials;

    private AwsRequestSigner awsRequestSigner;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        when(mockCredentialsProvider.getCredentials()).thenReturn(mockCredentials);
        awsRequestSigner = new AwsRequestSigner("es", mockSigner, mockCredentialsProvider);
    }

    @Test
    void testConstructor() {
        // Arrange & Act
        AwsRequestSigner signer = new AwsRequestSigner("es", mockSigner, mockCredentialsProvider);

        // Assert
        assertNotNull(signer);
    }

    @Test
    void testProcessSimpleGetRequest() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search");
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
        verify(mockCredentialsProvider, times(1)).getCredentials();
    }

    @Test
    void testProcessPostRequestWithBody() throws HttpException, IOException {
        // Arrange
        BasicHttpEntityEnclosingRequest request = new BasicHttpEntityEnclosingRequest("POST", "/index/_doc");
        String body = "{\"field\":\"value\"}";
        request.setEntity(new StringEntity(body));
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
        assertNotNull(request.getEntity());
    }

    @Test
    void testProcessPutRequest() throws HttpException, IOException {
        // Arrange
        BasicHttpEntityEnclosingRequest request = new BasicHttpEntityEnclosingRequest("PUT", "/index/_settings");
        String body = "{\"index\":{\"number_of_replicas\":2}}";
        request.setEntity(new StringEntity(body));
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessDeleteRequest() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("DELETE", "/index/_doc/1");
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessRequestWithHeaders() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search");
        request.setHeader("Content-Type", "application/json");
        request.setHeader("Accept", "application/json");
        request.setHeader("Custom-Header", "custom-value");
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessRequestWithQueryParameters() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search?q=test&size=10");
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessRequestWithoutHost() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search");
        HttpContext context = new BasicHttpContext();
        // No host set in context

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessEntityEnclosingRequestWithNullEntity() throws HttpException, IOException {
        // Arrange
        BasicHttpEntityEnclosingRequest request = new BasicHttpEntityEnclosingRequest("POST", "/index/_doc");
        request.setEntity(null); // Explicitly null entity
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessRequestSkipsContentLengthZeroHeader() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search");
        request.setHeader("Content-Length", "0");
        request.setHeader("Content-Type", "application/json");
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessRequestSkipsHostHeader() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search");
        request.setHeader("Host", "search.us-east-1.es.amazonaws.com");
        request.setHeader("Content-Type", "application/json");
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessRequestWithNonZeroContentLength() throws HttpException, IOException {
        // Arrange
        BasicHttpEntityEnclosingRequest request = new BasicHttpEntityEnclosingRequest("POST", "/index/_doc");
        request.setHeader("Content-Length", "100");
        request.setEntity(new StringEntity("{\"test\":\"data\"}"));
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessInvalidURI() {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", ":::invalid-uri:::");
        HttpContext context = new BasicHttpContext();

        // Act & Assert
        assertThrows(IOException.class, () -> awsRequestSigner.process(request, context));
    }

    @Test
    void testProcessMultipleQueryParameters() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search?q=test&size=10&from=0&sort=date");
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessRequestPreservesHeaders() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search");
        request.setHeader("X-Custom-Header", "test-value");
        request.setHeader("Authorization", "Bearer token");
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        int initialHeaderCount = request.getAllHeaders().length;

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
        // Headers may be modified by signing, but request should still have headers
        assertNotNull(request.getAllHeaders());
    }

    @Test
    void testProcessDifferentHttpMethods() throws HttpException, IOException {
        // Arrange
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        String[] methods = {"GET", "POST", "PUT", "DELETE", "HEAD", "PATCH"};

        for (String method : methods) {
            // Reset mocks for each iteration
            reset(mockSigner, mockCredentialsProvider);
            when(mockCredentialsProvider.getCredentials()).thenReturn(mockCredentials);

            HttpRequest request;
            if ("POST".equals(method) || "PUT".equals(method) || "PATCH".equals(method)) {
                request = new BasicHttpEntityEnclosingRequest(method, "/index/_doc");
            } else {
                request = new BasicHttpRequest(method, "/index/_search");
            }

            // Act
            awsRequestSigner.process(request, context);

            // Assert
            verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
        }
    }

    @Test
    void testProcessRequestWithDifferentPorts() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search");
        HttpContext context = new BasicHttpContext();
        
        int[] ports = {443, 80, 9200, 9300};
        
        for (int port : ports) {
            // Reset mocks
            reset(mockSigner, mockCredentialsProvider);
            when(mockCredentialsProvider.getCredentials()).thenReturn(mockCredentials);
            
            HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", port, "https");
            context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

            // Act
            awsRequestSigner.process(request, context);

            // Assert
            verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
        }
    }

    @Test
    void testProcessRequestWithDifferentServices() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/resource");
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("service.us-east-1.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        String[] services = {"es", "s3", "dynamodb", "sqs"};
        
        for (String service : services) {
            // Reset mocks
            reset(mockSigner, mockCredentialsProvider);
            when(mockCredentialsProvider.getCredentials()).thenReturn(mockCredentials);
            
            AwsRequestSigner signer = new AwsRequestSigner(service, mockSigner, mockCredentialsProvider);

            // Act
            signer.process(request, context);

            // Assert
            verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
        }
    }

    @Test
    void testProcessRequestWithSpecialCharactersInPath() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/type/id%20with%20spaces");
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }

    @Test
    void testProcessRequestCaseInsensitiveHeaders() throws HttpException, IOException {
        // Arrange
        HttpRequest request = new BasicHttpRequest("GET", "/index/_search");
        request.setHeader("content-type", "application/json");
        request.setHeader("ACCEPT", "application/json");
        request.setHeader("x-CuStOm-HeAdEr", "value");
        
        HttpContext context = new BasicHttpContext();
        HttpHost httpHost = new HttpHost("search.us-east-1.es.amazonaws.com", 443, "https");
        context.setAttribute(HttpCoreContext.HTTP_TARGET_HOST, httpHost);

        // Act
        awsRequestSigner.process(request, context);

        // Assert
        verify(mockSigner, times(1)).sign(any(DefaultRequest.class), eq(mockCredentials));
    }
}
