package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;

public class InformationLoggerTest {
    @Mocked
    private S3WorkspaceService s3WorkspaceService;

    private InformationLogger logger;

    @Before
    public void setUp()  {
        logger = new InformationLogger(s3WorkspaceService);
    }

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

}