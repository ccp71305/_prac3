package com.inttra.mercury.oceanschedules.process.common.eventhandler.logging;

import com.inttra.mercury.oceanschedules.process.common.s3.S3WorkspaceService;
import mockit.Deencapsulation;
import mockit.Mocked;
import mockit.integration.junit4.JMockit;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.assertEquals;

@RunWith(JMockit.class)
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
        List<Object> list = logger.getMessageList();
        assertEquals(message, list.get(0));
    }

    /**
     * Test adding a serializable object to list of messages
     */
    @Test
    public void testAddObject() {
        Set<Integer> testSet = new HashSet<>();
        testSet.add(1);
        testSet.add(2);

        logger.addObject(testSet);
        List<Object> list = logger.getMessageList();
        assertEquals(testSet, list.get(0));
    }

    /**
     * Test get immutable list of messages
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testGetMessageList() {
        String message = "this is a test";
        logger.addMessage(message);
        List<Object> list = logger.getMessageList();
        list.add(message);
    }

    /**
     * Test clearing list
     */
    @Test
    public void testClearList() {
        String message = "this is a test";
        logger.addMessage(message);
        List<Object> list = logger.getMessageList();
        assertEquals(list.size(), 1);

        logger.clearList();
        list = logger.getMessageList();
        assertEquals(list.size(), 0);

    }

    /**
     * Test createFilename
     */
    @Test
    public void testCreateFilename() {
        String s3Folder = "folder";
        String filename = Deencapsulation.invoke(logger, "createFilename", s3Folder);
        assertEquals(3, filename.split(S3WorkspaceService.S3_PATH_DELIMITER,-1).length);
    }

    /**
     * Test saving to S3 - without clearing list
     */
    @Test
    public void testSaveToS3WithoutClearingList() {
        String message = "this is a test";
        String s3Bucket = "bucket";
        String s3Folder = "folder";
        logger.addMessage(message);
        String filename = logger.saveToS3(s3Bucket, s3Folder, false);
        assertEquals(3, filename.split(S3WorkspaceService.S3_PATH_DELIMITER,-1).length);

        List<Object> list = logger.getMessageList();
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
        assertEquals(3, filename.split(S3WorkspaceService.S3_PATH_DELIMITER,-1).length);

        List<Object> list = logger.getMessageList();
        assertEquals(list.size(), 0);
    }

}