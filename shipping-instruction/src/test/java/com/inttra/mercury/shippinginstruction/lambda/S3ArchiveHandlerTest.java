package com.inttra.mercury.shippinginstruction.lambda;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.amazonaws.services.lambda.runtime.events.SQSEvent;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.model.PutObjectResult;
import com.inttra.mercury.shippinginstruction.dao.SIDao;
import com.inttra.mercury.shippinginstruction.model.SIVersion;
import org.apache.commons.io.IOUtils;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class S3ArchiveHandlerTest {
    private static final String VALID_SQS_BODY = loadResource("sqs_body.json");
    private static final String SI_CONTRACT = loadResource("si_contract.json");

    private S3ArchiveHandler s3ArchiveHandler;
    private String s3ArchiveBucket = "bucket";
    private SIDao siDao = mock(SIDao.class);
    private AmazonS3 s3Client = mock(AmazonS3.class);

    private static String loadResource(String resourceName) {
        String value;
        try (InputStream inputStream = S3ArchiveHandlerTest.class.getClassLoader().getResourceAsStream(resourceName)) {
            value = (inputStream == null) ? null : IOUtils.toString(inputStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
            value = null;
        }
        return value;
    }

    @BeforeEach
    public void setup() {
        s3ArchiveHandler = new S3ArchiveHandler(s3ArchiveBucket, siDao, s3Client);
    }

    @Test
    public void validTest() {
        SQSEvent sqsEvent = createSqsEvent(VALID_SQS_BODY);
        SIVersion siVersion = createSIVersion();
        when(siDao.load(anyString(), anyString())).thenReturn(siVersion);
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenReturn(new PutObjectResult());
        assertTrue(s3ArchiveHandler.handle(sqsEvent));
    }

    @Test
    public void missingDDBId() {
        SQSEvent sqsEvent = createSqsEvent(VALID_SQS_BODY.replace("\\\"ca07f5c9-6651-43a9-9ba7-c84144ae8a77\\\"", "null"));
        SIVersion siVersion = createSIVersion();
        when(siDao.load(anyString(), anyString())).thenReturn(siVersion);
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenReturn(new PutObjectResult());
        S3ArchiveHandlerException e = org.junit.jupiter.api.Assertions.assertThrows(S3ArchiveHandlerException.class, () -> s3ArchiveHandler.handle(sqsEvent));
        assertEquals("DynamoDB Key 'id' was not found in Keys.", e.getMessage());
    }

    @Test
    public void missingDDBSequence() {
        SQSEvent sqsEvent = createSqsEvent(VALID_SQS_BODY.replace("\\\"m_1592860664493_SIOriginal\\\"", "null"));
        SIVersion siVersion = createSIVersion();
        when(siDao.load(anyString(), anyString())).thenReturn(siVersion);
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenReturn(new PutObjectResult());
        S3ArchiveHandlerException e = org.junit.jupiter.api.Assertions.assertThrows(S3ArchiveHandlerException.class, () -> s3ArchiveHandler.handle(sqsEvent));
        assertEquals("DynamoDB Key 'sequenceNumber' was not found in Keys.", e.getMessage());
    }

    @Test
    public void invalidSiContract() {
        SQSEvent sqsEvent = createSqsEvent(VALID_SQS_BODY);
        SIVersion siVersion = createSIVersion();
        siVersion.setContract("BAD DATA");
        when(siDao.load(anyString(), anyString())).thenReturn(siVersion);
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenReturn(new PutObjectResult());
        S3ArchiveHandlerException e = org.junit.jupiter.api.Assertions.assertThrows(S3ArchiveHandlerException.class, () -> s3ArchiveHandler.handle(sqsEvent));
        assertEquals("Failed to write SI to S3 for Key Id -> ca07f5c9-6651-43a9-9ba7-c84144ae8a77, SequenceNumber -> m_1592860664493_SIOriginal", e.getMessage());
    }

    @Test
    public void testModify() {
        Logger myLoagger = (Logger) LoggerFactory.getLogger(S3ArchiveHandler.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        myLoagger.addAppender(listAppender);

        SQSEvent sqsEvent = createSqsEvent(VALID_SQS_BODY.replace("INSERT","MODIFY"));
        SIVersion siVersion = createSIVersion();
        when(siDao.load(anyString(), anyString())).thenReturn(siVersion);
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenReturn(new PutObjectResult());
        s3ArchiveHandler.handle(sqsEvent);
        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals("Received a modified SI - not writing to S3", logsList.get(2).getMessage());
    }

    @Test
    public void testRemove() {
        Logger myLogger = (Logger) LoggerFactory.getLogger(S3ArchiveHandler.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        myLogger.addAppender(listAppender);

        SQSEvent sqsEvent = createSqsEvent(VALID_SQS_BODY.replace("INSERT","REMOVE"));
        SIVersion siVersion = createSIVersion();
        when(siDao.load(anyString(), anyString())).thenReturn(siVersion);
        when(s3Client.putObject(anyString(), anyString(), anyString())).thenReturn(new PutObjectResult());
        s3ArchiveHandler.handle(sqsEvent);
        List<ILoggingEvent> logsList = listAppender.list;
        assertEquals("Received a deleted SI - not writing to S3", logsList.get(2).getMessage());
    }

    @Test
    public void testS3ArchiveHandlerExceptionConstructors() {
        S3ArchiveHandlerException ex1 = new S3ArchiveHandlerException();
        S3ArchiveHandlerException ex2 = new S3ArchiveHandlerException("msg");
        S3ArchiveHandlerException ex3 = new S3ArchiveHandlerException("msg", new RuntimeException("cause"));
        S3ArchiveHandlerException ex4 = new S3ArchiveHandlerException(new RuntimeException("cause"));
        // Validate construction and inheritance
        assertTrue(ex1 instanceof RuntimeException);
        assertEquals("msg", ex2.getMessage());
        assertEquals("msg", ex3.getMessage());
        assertEquals("cause", ex3.getCause().getMessage());
        assertEquals("cause", ex4.getCause().getMessage());
    }

    private SQSEvent createSqsEvent(String ... messageBody) {
        SQSEvent sqsEvent = new SQSEvent();
        List<SQSEvent.SQSMessage> messageList = new ArrayList<>();
        for (String msg : messageBody) {
            SQSEvent.SQSMessage sqsMessage = new SQSEvent.SQSMessage();
            sqsMessage.setBody(msg);
            messageList.add(sqsMessage);
        }
        sqsEvent.setRecords(messageList);
        return sqsEvent;
    }

    private SIVersion createSIVersion() {
        SIVersion siVersion = new SIVersion();
        siVersion.setContract(SI_CONTRACT);
        return siVersion;
    }

}