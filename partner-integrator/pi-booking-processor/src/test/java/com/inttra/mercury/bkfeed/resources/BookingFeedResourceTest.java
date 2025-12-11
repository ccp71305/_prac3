package com.inttra.mercury.bkfeed.resources;

import com.inttra.mercury.bkfeed.handler.impl.BookingFeedHandler;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.util.CMessageContext;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class BookingFeedResourceTest {

    private BookingFeedResource bookingFeedResource;

    @Mock
    private BookingFeedHandler bookingFeedHandler;

    @Mock
    private SecurityContext securityContext;

    @Mock
    private CMessageContext messageContext;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        bookingFeedResource = new BookingFeedResource(bookingFeedHandler);
    }

    @Test
    public void testConstructor() {
        BookingFeedResource resource = new BookingFeedResource(bookingFeedHandler);
        assertNotNull(resource);
    }

    @Test
    public void testProcessFeedMessage_Success() throws Exception {
        String message = "valid-message-content";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(messageContext);

            doNothing().when(bookingFeedHandler).processMessage(messageContext);

            Response response = bookingFeedResource.processFeedMessage(securityContext, message);

            assertNotNull(response);
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

            mockedStatic.verify(() -> CMessageContext.getMessageContext(message), times(1));
            verify(bookingFeedHandler, times(1)).processMessage(messageContext);
        }
    }

    @Test
    public void testProcessFeedMessage_WithNullMessage() {
        String message = null;

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenThrow(new RuntimeException("Null message"));

            Response response = bookingFeedResource.processFeedMessage(securityContext, message);

            assertNotNull(response);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            assertNotNull(response.getEntity());
            assertTrue(response.getEntity() instanceof Exception);
        }
    }

    @Test
    public void testProcessFeedMessage_WithEmptyMessage() {
        String message = "";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenThrow(new IllegalArgumentException("Empty message"));

            Response response = bookingFeedResource.processFeedMessage(securityContext, message);

            assertNotNull(response);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            assertNotNull(response.getEntity());
            assertTrue(response.getEntity() instanceof Exception);
        }
    }

    @Test
    public void testProcessFeedMessage_MessageContextThrowsException() {
        String message = "invalid-message";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenThrow(new EException("Failed to parse message"));

            Response response = bookingFeedResource.processFeedMessage(securityContext, message);

            assertNotNull(response);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            assertNotNull(response.getEntity());
            assertTrue(response.getEntity() instanceof Exception);
            assertTrue(response.getEntity() instanceof EException);
        }
    }

    @Test
    public void testProcessFeedMessage_HandlerThrowsException() throws Exception {
        String message = "valid-message";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(messageContext);

            EException expectedException = new EException("Processing failed");
            doThrow(expectedException).when(bookingFeedHandler).processMessage(messageContext);

            Response response = bookingFeedResource.processFeedMessage(securityContext, message);

            assertNotNull(response);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            assertNotNull(response.getEntity());
            assertEquals(expectedException, response.getEntity());

            verify(bookingFeedHandler, times(1)).processMessage(messageContext);
        }
    }

    @Test
    public void testProcessFeedMessage_HandlerThrowsRuntimeException() throws Exception {
        String message = "valid-message";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(messageContext);

            RuntimeException expectedException = new RuntimeException("Unexpected error");
            doThrow(expectedException).when(bookingFeedHandler).processMessage(messageContext);

            Response response = bookingFeedResource.processFeedMessage(securityContext, message);

            assertNotNull(response);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            assertNotNull(response.getEntity());
            assertEquals(expectedException, response.getEntity());

            verify(bookingFeedHandler, times(1)).processMessage(messageContext);
        }
    }

    @Test
    public void testProcessFeedMessage_WithNullSecurityContext() throws Exception {
        String message = "valid-message";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(messageContext);

            doNothing().when(bookingFeedHandler).processMessage(messageContext);

            Response response = bookingFeedResource.processFeedMessage(null, message);

            assertNotNull(response);
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());

            verify(bookingFeedHandler, times(1)).processMessage(messageContext);
        }
    }

    @Test
    public void testProcessFeedMessage_MultipleSuccessiveCalls() throws Exception {
        String message1 = "message-1";
        String message2 = "message-2";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            CMessageContext messageContext1 = mock(CMessageContext.class);
            CMessageContext messageContext2 = mock(CMessageContext.class);

            mockedStatic.when(() -> CMessageContext.getMessageContext(message1))
                    .thenReturn(messageContext1);
            mockedStatic.when(() -> CMessageContext.getMessageContext(message2))
                    .thenReturn(messageContext2);

            doNothing().when(bookingFeedHandler).processMessage(any(CMessageContext.class));

            Response response1 = bookingFeedResource.processFeedMessage(securityContext, message1);
            Response response2 = bookingFeedResource.processFeedMessage(securityContext, message2);

            assertNotNull(response1);
            assertEquals(Response.Status.OK.getStatusCode(), response1.getStatus());

            assertNotNull(response2);
            assertEquals(Response.Status.OK.getStatusCode(), response2.getStatus());

            verify(bookingFeedHandler, times(2)).processMessage(any(CMessageContext.class));
        }
    }

    @Test
    public void testProcessFeedMessage_SuccessAfterFailure() throws Exception {
        String failMessage = "fail-message";
        String successMessage = "success-message";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            // First call - failure
            mockedStatic.when(() -> CMessageContext.getMessageContext(failMessage))
                    .thenThrow(new EException("Parse error"));

            Response failResponse = bookingFeedResource.processFeedMessage(securityContext, failMessage);

            assertNotNull(failResponse);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), failResponse.getStatus());

            // Second call - success
            mockedStatic.when(() -> CMessageContext.getMessageContext(successMessage))
                    .thenReturn(messageContext);

            doNothing().when(bookingFeedHandler).processMessage(messageContext);

            Response successResponse = bookingFeedResource.processFeedMessage(securityContext, successMessage);

            assertNotNull(successResponse);
            assertEquals(Response.Status.OK.getStatusCode(), successResponse.getStatus());

            verify(bookingFeedHandler, times(1)).processMessage(messageContext);
        }
    }

    @Test
    public void testProcessFeedMessage_ResponseHasNoEntity_OnSuccess() throws Exception {
        String message = "valid-message";

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenReturn(messageContext);

            doNothing().when(bookingFeedHandler).processMessage(messageContext);

            Response response = bookingFeedResource.processFeedMessage(securityContext, message);

            assertNotNull(response);
            assertEquals(Response.Status.OK.getStatusCode(), response.getStatus());
            assertFalse(response.hasEntity());
        }
    }

    @Test
    public void testProcessFeedMessage_ResponseHasEntity_OnFailure() {
        String message = "invalid-message";
        Exception testException = new IllegalStateException("Test exception");

        try (MockedStatic<CMessageContext> mockedStatic = mockStatic(CMessageContext.class)) {
            mockedStatic.when(() -> CMessageContext.getMessageContext(message))
                    .thenThrow(testException);

            Response response = bookingFeedResource.processFeedMessage(securityContext, message);

            assertNotNull(response);
            assertEquals(Response.Status.BAD_REQUEST.getStatusCode(), response.getStatus());
            assertTrue(response.hasEntity());
            assertEquals(testException, response.getEntity());
        }
    }
}
