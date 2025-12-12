package com.inttra.mercury.bkfeed.listener;

import com.inttra.mercury.bkfeed.handler.impl.BookingFeedHandler;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.ilog.NDataFeedSubType;
import com.inttra.mercury.common.ilog.NDataFeedType;
import com.inttra.mercury.common.util.CMessageContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for BookingFeedTask
 * Comprehensive tests for full Sonar coverage
 */
class BookingFeedTaskTest {

    @Mock
    private BookingFeedHandler bookingFeedHandler;

    private BookingFeedTask bookingFeedTask;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        bookingFeedTask = new BookingFeedTask(bookingFeedHandler);
    }

    // ==================== Constructor Tests ====================

    @Test
    void testConstructor_InitializesWithBookingFeedHandler() {
        BookingFeedTask task = new BookingFeedTask(bookingFeedHandler);
        assertNotNull(task);
    }

    @Test
    void testConstructor_WithNullHandler() {
        BookingFeedTask task = new BookingFeedTask(null);
        assertNotNull(task);
    }

    // ==================== process() Method Tests ====================

    @Test
    void testProcess_WithValidMessageContext_CallsHandlerProcess() throws EException {
        String message = "test message";
        CMessageContext msgContext = new CMessageContext();
        msgContext.setTransactionId(new BigDecimal("123"));
        
        when(bookingFeedHandler.process(any(CMessageContext.class))).thenReturn(msgContext);
        
        CMessageContext result = bookingFeedTask.process(message, msgContext);
        
        assertNotNull(result);
        assertSame(msgContext, result);
        verify(bookingFeedHandler, times(1)).process(msgContext);
    }

    @Test
    void testProcess_WithNullMessage_ProcessesSuccessfully() throws EException {
        CMessageContext msgContext = new CMessageContext();
        msgContext.setTransactionId(new BigDecimal("456"));
        
        when(bookingFeedHandler.process(any(CMessageContext.class))).thenReturn(msgContext);
        
        CMessageContext result = bookingFeedTask.process(null, msgContext);
        
        assertNotNull(result);
        assertSame(msgContext, result);
        verify(bookingFeedHandler, times(1)).process(msgContext);
    }

    @Test
    void testProcess_WithEmptyMessage_ProcessesSuccessfully() throws EException {
        CMessageContext msgContext = new CMessageContext();
        msgContext.setTransactionId(new BigDecimal("789"));
        
        when(bookingFeedHandler.process(any(CMessageContext.class))).thenReturn(msgContext);
        
        CMessageContext result = bookingFeedTask.process("", msgContext);
        
        assertNotNull(result);
        assertSame(msgContext, result);
        verify(bookingFeedHandler, times(1)).process(msgContext);
    }

    @Test
    void testProcess_WhenHandlerThrowsException_PropagatesException() throws EException {
        String message = "test message";
        CMessageContext msgContext = new CMessageContext();
        
        EException expectedException = new EException("Handler error");
        doThrow(expectedException).when(bookingFeedHandler).process(any(CMessageContext.class));
        
        assertThrows(EException.class, () -> {
            bookingFeedTask.process(message, msgContext);
        });
        
        verify(bookingFeedHandler, times(1)).process(msgContext);
    }

    @Test
    void testProcess_WithNullMessageContext_HandlesGracefully() throws EException {
        String message = "test message";
        
        when(bookingFeedHandler.process(any(CMessageContext.class))).thenReturn(null);
        
        CMessageContext result = bookingFeedTask.process(message, null);
        
        assertNull(result);
        verify(bookingFeedHandler, times(1)).process(null);
    }

    @Test
    void testProcess_HandlerProcessCalledWithSameContext() throws EException {
        String message = "booking message";
        CMessageContext msgContext = new CMessageContext();
        msgContext.setTransactionId(new BigDecimal("789"));
        
        when(bookingFeedHandler.process(any(CMessageContext.class))).thenReturn(msgContext);
        
        CMessageContext result = bookingFeedTask.process(message, msgContext);
        
        assertEquals(new BigDecimal("789"), result.getTransactionId());
        verify(bookingFeedHandler, times(1)).process(msgContext);
    }

    @Test
    void testProcess_MultipleInvocations_EachCallsHandler() throws EException {
        CMessageContext msgContext1 = new CMessageContext();
        CMessageContext msgContext2 = new CMessageContext();
        
        when(bookingFeedHandler.process(any(CMessageContext.class))).thenReturn(msgContext1, msgContext2);
        
        bookingFeedTask.process("message1", msgContext1);
        bookingFeedTask.process("message2", msgContext2);
        
        verify(bookingFeedHandler, times(2)).process(any(CMessageContext.class));
    }

    @Test
    void testProcess_WhenHandlerThrowsRuntimeException_PropagatesException() throws EException {
        String message = "test message";
        CMessageContext msgContext = new CMessageContext();
        
        RuntimeException expectedException = new RuntimeException("Unexpected error");
        doThrow(expectedException).when(bookingFeedHandler).process(any(CMessageContext.class));
        
        assertThrows(RuntimeException.class, () -> {
            bookingFeedTask.process(message, msgContext);
        });
        
        verify(bookingFeedHandler, times(1)).process(msgContext);
    }

    @Test
    void testProcess_ReturnsOriginalContext_NotNewInstance() throws EException {
        String message = "test";
        CMessageContext originalContext = new CMessageContext();
        originalContext.setTransactionId(new BigDecimal("999"));
        
        when(bookingFeedHandler.process(any(CMessageContext.class))).thenReturn(originalContext);
        
        CMessageContext returnedContext = bookingFeedTask.process(message, originalContext);
        
        assertSame(originalContext, returnedContext);
        assertEquals(new BigDecimal("999"), returnedContext.getTransactionId());
    }

    // ==================== Integration Tests ====================

    @Test
    void testProcess_WithComplexMessageContext_PreservesAllData() throws EException {
        String message = "complex message";
        CMessageContext msgContext = new CMessageContext();
        msgContext.setTransactionId(new BigDecimal("12345"));
        msgContext.setDataFeedType(NDataFeedType.BOOKING);
        msgContext.setDataFeedSubType(NDataFeedSubType.BOOKING_CUSTOMER);
        
        when(bookingFeedHandler.process(any(CMessageContext.class))).thenReturn(msgContext);
        
        CMessageContext result = bookingFeedTask.process(message, msgContext);
        
        assertEquals(new BigDecimal("12345"), result.getTransactionId());
        assertEquals(NDataFeedType.BOOKING, result.getDataFeedType());
        assertEquals(NDataFeedSubType.BOOKING_CUSTOMER, result.getDataFeedSubType());
        verify(bookingFeedHandler, times(1)).process(msgContext);
    }

    @Test
    void testProcess_HandlerModifiesContext_ChangesReflectedInResult() throws EException {
        String message = "test";
        CMessageContext msgContext = new CMessageContext();
        msgContext.setTransactionId(new BigDecimal("100"));
        
        doAnswer(invocation -> {
            CMessageContext ctx = invocation.getArgument(0);
            ctx.setTransactionId(new BigDecimal("200"));
            return ctx;
        }).when(bookingFeedHandler).process(any(CMessageContext.class));
        
        CMessageContext result = bookingFeedTask.process(message, msgContext);
        
        assertEquals(new BigDecimal("200"), result.getTransactionId());
    }
}
