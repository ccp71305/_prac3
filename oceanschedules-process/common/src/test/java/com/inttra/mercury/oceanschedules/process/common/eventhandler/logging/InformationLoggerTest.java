package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class InformationLoggerTest {
    @Mock
    private S3WorkspaceService s3WorkspaceService;

    private InformationLogger logger;

    private static final String BUCKET_NAME = "test-bucket";
    private static final String FOLDER_NAME = "test-folder";
    private static final String TEST_MESSAGE = "Test message";

    @Before
    public void setUp()  {
        logger = new InformationLogger(s3WorkspaceService);
    }

    // ===== Constructor Tests =====

    @Test
    public void testConstructor_InitializesCorrectly() {
        // Arrange & Act
        InformationLogger informationLogger = new InformationLogger(s3WorkspaceService);

        // Assert
        assertNotNull(informationLogger);
        assertNotNull(informationLogger.getMessageList());
        assertTrue(informationLogger.getMessageList().isEmpty());
    }

    // ===== addMessage Tests =====

    /**
     * Test adding a string message to list of messages
     */
    @Test
    public void testAddMessage() {
        String message = "this is a test";
        logger.addMessage(message);
        List<String> list = logger.getMessageList();
        assertEquals(message, list.get(0));
    }

    @Test
    public void testAddMessage_MultipleMessages() {
        logger.addMessage("Message 1");
        logger.addMessage("Message 2");
        logger.addMessage("Message 3");
        List<String> messages = logger.getMessageList();
        assertEquals(3, messages.size());
        assertEquals("Message 1", messages.get(0));
        assertEquals("Message 2", messages.get(1));
        assertEquals("Message 3", messages.get(2));
    }

    @Test
    public void testAddMessage_NullMessage() {
        logger.addMessage(null);
        List<String> messages = logger.getMessageList();
        assertEquals(1, messages.size());
        assertNull(messages.get(0));
    }

    @Test
    public void testAddMessage_EmptyMessage() {
        logger.addMessage("");
        List<String> messages = logger.getMessageList();
        assertEquals(1, messages.size());
        assertEquals("", messages.get(0));
    }

    // ===== getMessageList Tests =====

    @Test
    public void testGetMessageList_InitiallyEmpty() {
        List<String> messages = logger.getMessageList();
        assertNotNull(messages);
        assertTrue(messages.isEmpty());
    }

    @Test
    public void testGetMessageList_ReturnsCurrentMessages() {
        logger.addMessage("Message 1");
        logger.addMessage("Message 2");
        List<String> messages = logger.getMessageList();
        assertEquals(2, messages.size());
        assertEquals("Message 1", messages.get(0));
        assertEquals("Message 2", messages.get(1));
    }

    // ===== clearList Tests =====

    /**
     * Test clearing list
     */
    @Test
    public void testClearList() {
        String message = "this is a test";
        logger.addMessage(message);
        List<String> list = logger.getMessageList();
        assertEquals(list.size(), 1);

        logger.clearList();
        list = logger.getMessageList();
        assertEquals(list.size(), 0);
    }

    @Test
    public void testClearList_WhenAlreadyEmpty() {
        logger.clearList();
        assertTrue(logger.getMessageList().isEmpty());
    }

    @Test
    public void testClearList_CanAddMessagesAfterClearing() {
        logger.addMessage("Message 1");
        logger.clearList();
        logger.addMessage("Message 2");
        List<String> messages = logger.getMessageList();
        assertEquals(1, messages.size());
        assertEquals("Message 2", messages.get(0));
    }

    // ===== addInfoLog Tests =====

    @Test
    public void testAddInfoLog_AddsMessageWithInfoTag() {
        logger.addInfoLog(TEST_MESSAGE);
        List<String> messages = logger.getMessageList();
        assertEquals(1, messages.size());
        assertTrue(messages.get(0).contains(InformationLogger.INFO_TAG));
        assertTrue(messages.get(0).contains(TEST_MESSAGE));
        assertTrue(messages.get(0).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} INFO: " + TEST_MESSAGE));
    }

    @Test
    public void testAddInfoLog_FormatsTimestampCorrectly() {
        logger.addInfoLog(TEST_MESSAGE);
        List<String> messages = logger.getMessageList();
        assertTrue(messages.get(0).matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} .*"));
    }

    @Test
    public void testAddInfoLog_MultipleMessages() {
        logger.addInfoLog("Info 1");
        logger.addInfoLog("Info 2");
        List<String> messages = logger.getMessageList();
        assertEquals(2, messages.size());
        assertTrue(messages.get(0).contains("Info 1"));
        assertTrue(messages.get(1).contains("Info 2"));
    }

    // ===== addWarnLog Tests =====

    @Test
    public void testAddWarnLog_AddsMessageWithWarnTag() {
        logger.addWarnLog(TEST_MESSAGE);
        List<String> messages = logger.getMessageList();
        assertEquals(1, messages.size());
        assertTrue(messages.get(0).contains(InformationLogger.WARN_TAG));
        assertTrue(messages.get(0).contains(TEST_MESSAGE));
        assertTrue(messages.get(0).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} WARNING: " + TEST_MESSAGE));
    }

    @Test
    public void testAddWarnLog_FormatsTimestampCorrectly() {
        logger.addWarnLog(TEST_MESSAGE);
        assertTrue(logger.getMessageList().get(0).matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} .*"));
    }

    // ===== addErrorLog Tests =====

    @Test
    public void testAddErrorLog_AddsMessageWithErrorTag() {
        logger.addErrorLog(TEST_MESSAGE);
        List<String> messages = logger.getMessageList();
        assertEquals(1, messages.size());
        assertTrue(messages.get(0).contains(InformationLogger.ERROR_TAG));
        assertTrue(messages.get(0).contains(TEST_MESSAGE));
        assertTrue(messages.get(0).matches("\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} ERROR: " + TEST_MESSAGE));
    }

    @Test
    public void testAddErrorLog_FormatsTimestampCorrectly() {
        logger.addErrorLog(TEST_MESSAGE);
        assertTrue(logger.getMessageList().get(0).matches("^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}\\.\\d{3} .*"));
    }

    // ===== addLog Tests =====

    @Test
    public void testAddLog_AddsMessageWithoutTag() {
        logger.addLog(TEST_MESSAGE);
        List<String> messages = logger.getMessageList();
        assertEquals(1, messages.size());
        assertEquals(TEST_MESSAGE, messages.get(0));
    }

    @Test
    public void testAddLog_DoesNotAddTimestamp() {
        logger.addLog(TEST_MESSAGE);
        List<String> messages = logger.getMessageList();
        assertEquals(TEST_MESSAGE, messages.get(0));
        assertFalse(messages.get(0).matches("^\\d{4}-\\d{2}-\\d{2} .*"));
    }

    /**
     * Test saving to S3 - without clearing list
     */
    @Test
    public void testSaveToS3WithoutClearingList() {
        String message = "this is a test";
        String s3Bucket = "bucket";
        String s3Folder = "folder1/folder2";
        logger.addMessage(message);
        String filename = logger.saveToS3(s3Bucket, s3Folder, false);
        assertEquals(3, filename.split(S3WorkspaceService.S3_PATH_DELIMITER,-1).length);

        List<String> list = logger.getMessageList();
        assertEquals(list.size(), 1);
    }

    /**
     * Test saving to S3 - with clearing list
     */
    @Test
    public void testSaveToS3WitClearingList() {
        String message = "this is a test";
        String s3Bucket = "bucket";
        String s3Folder = "folder";
        logger.addMessage(message);
        String filename = logger.saveToS3(s3Bucket, s3Folder, true);
        assertEquals(2, filename.split(S3WorkspaceService.S3_PATH_DELIMITER,-1).length);

        List<String> list = logger.getMessageList();
        assertEquals(list.size(), 0);
    }

    @Test
    public void testSaveToS3_CreatesCorrectContent() {
        logger.addMessage("Message 1");
        logger.addMessage("Message 2");
        logger.addMessage("Message 3");
        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        logger.saveToS3(BUCKET_NAME, FOLDER_NAME, false);
        verify(s3WorkspaceService).putObject(eq(BUCKET_NAME), anyString(), contentCaptor.capture());
        assertEquals("Message 1\nMessage 2\nMessage 3", contentCaptor.getValue());
    }

    @Test
    public void testSaveToS3_CreatesUniqueFilename() {
        logger.addMessage(TEST_MESSAGE);
        String result1 = logger.saveToS3(BUCKET_NAME, FOLDER_NAME, false);
        String result2 = logger.saveToS3(BUCKET_NAME, FOLDER_NAME, false);
        assertNotEquals(result1, result2);
        assertTrue(result1.matches(FOLDER_NAME + "/[0-9a-f-]{36}\\.json"));
        assertTrue(result2.matches(FOLDER_NAME + "/[0-9a-f-]{36}\\.json"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveToS3_ThrowsException_WhenBucketIsNull() {
        logger.addMessage(TEST_MESSAGE);
        logger.saveToS3(null, FOLDER_NAME, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveToS3_ThrowsException_WhenBucketIsEmpty() {
        logger.addMessage(TEST_MESSAGE);
        logger.saveToS3("", FOLDER_NAME, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveToS3_ThrowsException_WhenFolderIsNull() {
        logger.addMessage(TEST_MESSAGE);
        logger.saveToS3(BUCKET_NAME, null, false);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSaveToS3_ThrowsException_WhenFolderIsEmpty() {
        logger.addMessage(TEST_MESSAGE);
        logger.saveToS3(BUCKET_NAME, "", false);
    }

    @Test
    public void testSaveToS3_EmptyMessageList() {
        String result = logger.saveToS3(BUCKET_NAME, FOLDER_NAME, false);
        assertNotNull(result);
        ArgumentCaptor<String> contentCaptor = ArgumentCaptor.forClass(String.class);
        verify(s3WorkspaceService).putObject(eq(BUCKET_NAME), eq(result), contentCaptor.capture());
        assertEquals("", contentCaptor.getValue());
    }

    // ===== Report Tests =====

    @Test
    public void testStartReport_CreatesFile() throws IOException {
        String filename = "test-report-" + System.currentTimeMillis() + ".txt";
        logger.startReport(filename);
    }

    @Test
    public void testAppendToReport_AppendsContent() throws IOException {
        String filename = "test-report-" + System.currentTimeMillis() + ".txt";
        logger.startReport(filename);
        logger.appendToReport("Line 1\n");
        logger.appendToReport("Line 2\n");
    }

    @Test
    public void testCloseReportAndSaveToS3_Success() throws IOException {
        String filename = "test-report-" + System.currentTimeMillis() + ".txt";
        logger.startReport(filename);
        logger.appendToReport("Test content\n");
        String result = logger.closeReportAndSaveToS3(BUCKET_NAME, FOLDER_NAME);
        assertNotNull(result);
        assertTrue(result.startsWith("s3://" + BUCKET_NAME + "/" + FOLDER_NAME + "/"));
        assertTrue(result.endsWith(filename));
        verify(s3WorkspaceService).multiPartUpload(eq(BUCKET_NAME), anyString(), any(File.class));
    }

    @Test
    public void testCloseReportAndSaveToS3_CorrectS3Path() throws IOException {
        String filename = "report-" + System.currentTimeMillis() + ".txt";
        logger.startReport(filename);
        logger.appendToReport("Content");
        ArgumentCaptor<String> keyCaptor = ArgumentCaptor.forClass(String.class);
        String result = logger.closeReportAndSaveToS3(BUCKET_NAME, FOLDER_NAME);
        verify(s3WorkspaceService).multiPartUpload(eq(BUCKET_NAME), keyCaptor.capture(), any(File.class));
        assertEquals(FOLDER_NAME + "/" + filename, keyCaptor.getValue());
        assertEquals("s3://" + BUCKET_NAME + "/" + FOLDER_NAME + "/" + filename, result);
    }

    // ===== Integration Tests =====

    @Test
    public void testCompleteWorkflow_AddMessagesAndSaveToS3() {
        logger.addInfoLog("Info message");
        logger.addWarnLog("Warning message");
        logger.addErrorLog("Error message");
        logger.addLog("Plain message");
        String result = logger.saveToS3(BUCKET_NAME, FOLDER_NAME, true);
        assertNotNull(result);
        assertTrue(result.contains(FOLDER_NAME));
        assertTrue(logger.getMessageList().isEmpty());
        verify(s3WorkspaceService).putObject(eq(BUCKET_NAME), eq(result), anyString());
    }

    @Test
    public void testCompleteWorkflow_ReportLifecycle() throws IOException {
        String filename = "lifecycle-" + System.currentTimeMillis() + ".txt";
        logger.startReport(filename);
        logger.appendToReport("Header\n");
        logger.appendToReport("Content line 1\n");
        String result = logger.closeReportAndSaveToS3(BUCKET_NAME, FOLDER_NAME);
        assertNotNull(result);
        assertTrue(result.contains(filename));
        verify(s3WorkspaceService).multiPartUpload(eq(BUCKET_NAME), contains(filename), any(File.class));
    }

    @Test
    public void testMessageOrdering_MaintainsInsertionOrder() {
        for (int i = 1; i <= 10; i++) {
            logger.addMessage("Message " + i);
        }
        List<String> messages = logger.getMessageList();
        assertEquals(10, messages.size());
        for (int i = 0; i < 10; i++) {
            assertEquals("Message " + (i + 1), messages.get(i));
        }
    }

    @Test
    public void testMixedLogTypes_AllCaptured() {
        logger.addInfoLog("Info");
        logger.addWarnLog("Warn");
        logger.addErrorLog("Error");
        logger.addLog("Plain");
        logger.addMessage("Raw");
        List<String> messages = logger.getMessageList();
        assertEquals(5, messages.size());
        assertTrue(messages.get(0).contains("INFO"));
        assertTrue(messages.get(1).contains("WARNING"));
        assertTrue(messages.get(2).contains("ERROR"));
        assertEquals("Plain", messages.get(3));
        assertEquals("Raw", messages.get(4));
    }

    @Test
    public void testConstants_HaveCorrectValues() {
        assertEquals("INFO", InformationLogger.INFO_TAG);
        assertEquals("WARNING", InformationLogger.WARN_TAG);
        assertEquals("ERROR", InformationLogger.ERROR_TAG);
    }

}