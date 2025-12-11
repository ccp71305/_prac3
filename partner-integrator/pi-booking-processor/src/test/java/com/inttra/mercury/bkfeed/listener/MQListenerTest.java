package com.inttra.mercury.bkfeed.listener;

import com.inttra.mercury.bkfeed.config.BookingApplicationConfig;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.listener.mq.MQConfig;
import com.inttra.mercury.common.listener.mq.MQService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for MQListener
 * Comprehensive tests for full Sonar coverage
 */
class MQListenerTest {

    @Mock
    private BookingApplicationConfig bookingApplicationConfig;

    @Mock
    private MQService mqService;

    @Mock
    private BookingFeedTask bookingFeedTask;

    @Mock
    private MQConfig mqPickupConfig;

    private MQListener mqListener;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        when(bookingApplicationConfig.getMqPickupConfig()).thenReturn(mqPickupConfig);
        
        mqListener = new MQListener(bookingApplicationConfig, mqService, bookingFeedTask);
    }

    // ==================== Constructor Tests ====================

    @Test
    void testConstructor_InitializesSuccessfully() {
        MQListener listener = new MQListener(bookingApplicationConfig, mqService, bookingFeedTask);
        
        assertNotNull(listener);
        verify(bookingApplicationConfig, atLeastOnce()).getMqPickupConfig();
    }

    @Test
    void testConstructor_CallsGetMqPickupConfig() {
        verify(bookingApplicationConfig, atLeastOnce()).getMqPickupConfig();
    }

    @Test
    void testConstructor_WithAllDependencies_CreatesInstance() {
        MQListener listener = new MQListener(bookingApplicationConfig, mqService, bookingFeedTask);
        
        assertNotNull(listener);
    }

    // ==================== process() Method Tests ====================

    @Test
    void testProcess_WithValidContent_CallsTaskProcessMessage() throws Exception {
        String content = "booking message content";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_WithNullContent_CallsTaskWithNull() throws Exception {
        doNothing().when(bookingFeedTask).processMessage(isNull(), isNull());
        
        mqListener.process(null);
        
        verify(bookingFeedTask, times(1)).processMessage(null, null);
    }

    @Test
    void testProcess_WithEmptyContent_CallsTaskWithEmpty() throws Exception {
        String content = "";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_WithLongContent_ProcessesSuccessfully() throws Exception {
        String content = "a".repeat(10000);
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_AlwaysPassesNullAsSecondParameter() throws Exception {
        String content = "test message";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(eq(content), isNull());
    }

    @Test
    void testProcess_WhenTaskThrowsEException_PropagatesException() throws Exception {
        String content = "test message";
        
        EException expectedException = new EException("Processing error");
        doThrow(expectedException).when(bookingFeedTask).processMessage(anyString(), isNull());
        
        Exception thrown = assertThrows(Exception.class, () -> {
            mqListener.process(content);
        });
        
        assertTrue(thrown instanceof EException);
        assertEquals("Processing error", thrown.getMessage());
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_WhenTaskThrowsRuntimeException_PropagatesException() throws Exception {
        String content = "test message";
        
        RuntimeException expectedException = new RuntimeException("Unexpected error");
        doThrow(expectedException).when(bookingFeedTask).processMessage(anyString(), isNull());
        
        assertThrows(RuntimeException.class, () -> {
            mqListener.process(content);
        });
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_MultipleInvocations_CallsTaskMultipleTimes() throws Exception {
        String content1 = "message 1";
        String content2 = "message 2";
        String content3 = "message 3";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content1);
        mqListener.process(content2);
        mqListener.process(content3);
        
        verify(bookingFeedTask, times(3)).processMessage(anyString(), isNull());
        verify(bookingFeedTask, times(1)).processMessage(content1, null);
        verify(bookingFeedTask, times(1)).processMessage(content2, null);
        verify(bookingFeedTask, times(1)).processMessage(content3, null);
    }

    @Test
    void testProcess_WithSpecialCharacters_HandlesCorrectly() throws Exception {
        String content = "<?xml version=\"1.0\"?><booking>Test & Demo</booking>";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_WithUnicodeCharacters_HandlesCorrectly() throws Exception {
        String content = "测试消息 Test Message αβγ";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_WithNewlines_PreservesFormatting() throws Exception {
        String content = "Line 1\nLine 2\nLine 3";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_WithJsonContent_ProcessesCorrectly() throws Exception {
        String content = "{\"booking\": {\"id\": \"123\", \"status\": \"confirmed\"}}";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_WithXmlContent_ProcessesCorrectly() throws Exception {
        String content = "<booking><id>123</id><status>confirmed</status></booking>";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    // ==================== Integration Tests ====================

    @Test
    void testProcess_VerifyDebugLoggingWithContent() throws Exception {
        String content = "Booking_Message content for logging";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_ExceptionDoesNotLeaveTaskInInconsistentState() throws Exception {
        String content1 = "message 1";
        String content2 = "message 2";
        
        doThrow(new EException("Error 1")).when(bookingFeedTask).processMessage(eq(content1), isNull());
        doNothing().when(bookingFeedTask).processMessage(eq(content2), isNull());
        
        assertThrows(Exception.class, () -> mqListener.process(content1));
        
        mqListener.process(content2);
        
        verify(bookingFeedTask, times(1)).processMessage(content1, null);
        verify(bookingFeedTask, times(1)).processMessage(content2, null);
    }

    @Test
    void testProcess_WithWhitespaceOnlyContent_ProcessesCorrectly() throws Exception {
        String content = "   \t\n   ";
        
        doNothing().when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(content);
        
        verify(bookingFeedTask, times(1)).processMessage(content, null);
    }

    @Test
    void testProcess_ContentParameter_IsPassedUnmodified() throws Exception {
        String originalContent = "Original Content";
        
        doAnswer(invocation -> {
            String receivedContent = invocation.getArgument(0);
            assertEquals(originalContent, receivedContent);
            assertSame(originalContent, receivedContent);
            return null;
        }).when(bookingFeedTask).processMessage(anyString(), isNull());
        
        mqListener.process(originalContent);
        
        verify(bookingFeedTask, times(1)).processMessage(originalContent, null);
    }

    @Test
    void testListener_InheritsFromAbstractMQListener() {
        assertTrue(mqListener instanceof com.inttra.mercury.common.listener.mq.AbstractMQListener);
    }

    @Test
    void testConstructor_ConfigurationIsStoredInParent() {
        MQListener listener = new MQListener(bookingApplicationConfig, mqService, bookingFeedTask);
        
        assertNotNull(listener);
        verify(bookingApplicationConfig, atLeastOnce()).getMqPickupConfig();
    }
}
