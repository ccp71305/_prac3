package com.inttra.mercury.oceanschedules.portpair.generator.interceptor;

import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.RequestLine;
import org.apache.http.protocol.HttpContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ElasticRequestInterceptor}.
 * Tests HTTP request interception logic for Elasticsearch requests.
 */
class ElasticRequestInterceptorTest {

    private ElasticRequestInterceptor interceptor;

    @Mock
    private HttpRequest mockHttpRequest;

    @Mock
    private HttpContext mockHttpContext;

    @Mock
    private RequestLine mockRequestLine;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        interceptor = new ElasticRequestInterceptor();
        when(mockHttpRequest.getRequestLine()).thenReturn(mockRequestLine);
    }

    @Test
    void testConstructor() {
        assertNotNull(interceptor, "ElasticRequestInterceptor should be instantiated");
    }

    @Test
    void testProcess_GetRequest_RemovesContentLength() throws HttpException, IOException {
        // Given: GET request
        when(mockRequestLine.getMethod()).thenReturn("GET");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should be removed
        verify(mockHttpRequest).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_DeleteRequest_RemovesContentLength() throws HttpException, IOException {
        // Given: DELETE request
        when(mockRequestLine.getMethod()).thenReturn("DELETE");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should be removed
        verify(mockHttpRequest).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_PostRequest_DoesNotRemoveContentLength() throws HttpException, IOException {
        // Given: POST request
        when(mockRequestLine.getMethod()).thenReturn("POST");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_PutRequest_DoesNotRemoveContentLength() throws HttpException, IOException {
        // Given: PUT request
        when(mockRequestLine.getMethod()).thenReturn("PUT");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_PatchRequest_DoesNotRemoveContentLength() throws HttpException, IOException {
        // Given: PATCH request
        when(mockRequestLine.getMethod()).thenReturn("PATCH");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_HeadRequest_DoesNotRemoveContentLength() throws HttpException, IOException {
        // Given: HEAD request
        when(mockRequestLine.getMethod()).thenReturn("HEAD");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_OptionsRequest_DoesNotRemoveContentLength() throws HttpException, IOException {
        // Given: OPTIONS request
        when(mockRequestLine.getMethod()).thenReturn("OPTIONS");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_LowercaseGetRequest_DoesNotRemoveContentLength() throws HttpException, IOException {
        // Given: lowercase get request (should not match)
        when(mockRequestLine.getMethod()).thenReturn("get");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed (case-sensitive)
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_LowercaseDeleteRequest_DoesNotRemoveContentLength() throws HttpException, IOException {
        // Given: lowercase delete request (should not match)
        when(mockRequestLine.getMethod()).thenReturn("delete");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed (case-sensitive)
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_NullHttpContext() throws HttpException, IOException {
        // Given: GET request with null context
        when(mockRequestLine.getMethod()).thenReturn("GET");

        // When & Then: should not throw exception with null context
        assertDoesNotThrow(() -> {
            interceptor.process(mockHttpRequest, null);
        });

        verify(mockHttpRequest).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_MultipleGetRequests() throws HttpException, IOException {
        // Given: multiple GET requests
        when(mockRequestLine.getMethod()).thenReturn("GET");

        // When: processing multiple requests
        interceptor.process(mockHttpRequest, mockHttpContext);
        interceptor.process(mockHttpRequest, mockHttpContext);
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should be removed each time
        verify(mockHttpRequest, times(3)).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_MultipleDeleteRequests() throws HttpException, IOException {
        // Given: multiple DELETE requests
        when(mockRequestLine.getMethod()).thenReturn("DELETE");

        // When: processing multiple requests
        interceptor.process(mockHttpRequest, mockHttpContext);
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should be removed each time
        verify(mockHttpRequest, times(2)).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_AlternatingRequestMethods() throws HttpException, IOException {
        // Given: alternating request methods
        // When & Then: GET removes header
        when(mockRequestLine.getMethod()).thenReturn("GET");
        interceptor.process(mockHttpRequest, mockHttpContext);
        verify(mockHttpRequest, times(1)).removeHeaders("Content-Length");

        // POST doesn't remove header
        when(mockRequestLine.getMethod()).thenReturn("POST");
        interceptor.process(mockHttpRequest, mockHttpContext);
        verify(mockHttpRequest, times(1)).removeHeaders("Content-Length");

        // DELETE removes header
        when(mockRequestLine.getMethod()).thenReturn("DELETE");
        interceptor.process(mockHttpRequest, mockHttpContext);
        verify(mockHttpRequest, times(2)).removeHeaders("Content-Length");

        // PUT doesn't remove header
        when(mockRequestLine.getMethod()).thenReturn("PUT");
        interceptor.process(mockHttpRequest, mockHttpContext);
        verify(mockHttpRequest, times(2)).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_EmptyMethodString() throws HttpException, IOException {
        // Given: empty method string
        when(mockRequestLine.getMethod()).thenReturn("");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }

    @Test
    void testProcess_WhitespaceMethod() throws HttpException, IOException {
        // Given: whitespace method
        when(mockRequestLine.getMethod()).thenReturn("   ");

        // When: processing the request
        interceptor.process(mockHttpRequest, mockHttpContext);

        // Then: Content-Length header should NOT be removed
        verify(mockHttpRequest, never()).removeHeaders("Content-Length");
    }
}
