package com.inttra.mercury.dynamo.util;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapperConfig;
import com.google.common.base.Strings;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import org.junit.Test;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

public class DynamoSupportTest {
    private GZip gZip = mock(GZip.class);
    private AmazonDynamoDB amazonDynamoDB = mock(AmazonDynamoDB.class);

    @Test
    public void objectToStringNullInput() {
        DynamoSupport dynamoSupport = new DynamoSupport(gZip);
        assertNull(dynamoSupport.objectToString(null));
    }

    @Test(expected = DynamoSupportException.class)
    public void objectToStringFailed() throws IOException {
        when(gZip.compress(any(byte[].class))).thenThrow(new IOException("mocked error"));
        DynamoSupport dynamoSupport = new DynamoSupport(gZip);
        String input = Strings.repeat("sample", 40000000);
        dynamoSupport.objectToString(input);
    }

    @Test
    public void objectToStringSmallInput() throws IOException {
        DynamoSupport dynamoSupport = new DynamoSupport(gZip);
        List<String> input = new ArrayList<>();
        input.add("a");
        input.add("b");
        String expectedResult = "java.util.ArrayList:[\"a\",\"b\"]";
        String actualResult = dynamoSupport.objectToString(input);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void objectToStringLargeInput() throws IOException {
        byte[] compressResult = {31, -117, 8, 0, 0, 0, 0, 0, 0, 0, 43, -51, 75, -50, -49, 45, 40, 74, 45, 46, 78, 77, 81, 40, -50, 47, 45, 74, 78, 85, 72, 73, 44, 73, 4, 0, 10, 11, -48, 123, 24, 0, 0, 0};
        when(gZip.compress(any(byte[].class))).thenReturn(compressResult);
        DynamoSupport dynamoSupport = new DynamoSupport(gZip);
        List<String> input = new ArrayList<>();
        String sample = "sample";
        int loopCount = 4000000;
        for (int i = 0; i < loopCount; i++) {
            input.add(sample);
        }
        String objectAsJsonStringLength = String.valueOf(loopCount * (sample.length() + 3) + 1);
        String actualResult = dynamoSupport.objectToString(input);
        assertEquals(objectAsJsonStringLength, actualResult.split("\\|",2)[0]);
    }

    @Test
    public void stringToObjectNullInput() {
        DynamoSupport dynamoSupport = new DynamoSupport(gZip);
        assertNull(dynamoSupport.stringToObject(null));
    }

    @Test
    public void stringToObjectInvalidSmallInput() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("bad");
        } catch (DynamoSupportException e) {
            assertEquals("Input string could not be split into two element array. Found 1", e.getMessage());
        }
    }

    @Test
    public void stringToObjectInvalidLargeInputMissingPipe() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("1bad");
        } catch (DynamoSupportException e) {
            assertEquals("Expected 2 elements with compressed input but found 1", e.getMessage());
        }
    }

    @Test
    public void stringToObjectInvalidLargeInputMissingColon() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("1|bad");
        } catch (DynamoSupportException e) {
            assertEquals("Input string could not be split into two element array. Found 1", e.getMessage());;
        }
    }

    @Test
    public void stringToObjectInvalidLargeInputGzipFailure() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("1|bad:bad");
        } catch (DynamoSupportException e) {
            assertEquals("Input is not a GZIP compressed. Could not decompress", e.getMessage());
        }
    }

    @Test
    public void stringToObjectInvalidLargeInputDecodeFailure() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("1|bad:");
        } catch (DynamoSupportException e) {
            assertEquals("Input is not Base64 encoded. Could not decode", e.getMessage());
        }
    }

    @Test
    public void stringToObjectInvalidClassTypeFailure() throws IOException {
        try {
            when(gZip.decompress(any(byte[].class))).thenReturn("[\"sample input\"]".getBytes());
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("36000001|:H4sIAAAAAAAAACvNS87PLShKLS5OTVEozi8tSk5VSEksSQQACgvQexgAAAA=");
        } catch (DynamoSupportException e) {
            assertEquals("Could not find Class type for given input value ''", e.getMessage());
        }
    }

    @Test(expected = ClassCastException.class)
    public void stringToObjectCastFailure() throws IOException {
        when(gZip.decompress(any(byte[].class))).thenReturn("[\"sample input\"]".getBytes());
        DynamoSupport dynamoSupport = new DynamoSupport(gZip);
        String result = dynamoSupport.stringToObject("36000001|java.util.ArrayList:H4sIAAAAAAAAACvNS87PLShKLS5OTVEozi8tSk5VSEksSQQACgvQexgAAAA=");
    }

    @Test
    public void stringToObject() throws IOException {
        when(gZip.decompress(any(byte[].class))).thenReturn("[\"sample input\"]".getBytes());
        DynamoSupport dynamoSupport = new DynamoSupport(gZip);
        List<String> result = dynamoSupport.stringToObject("36000001|java.util.ArrayList:H4sIAAAAAAAAACvNS87PLShKLS5OTVEozi8tSk5VSEksSQQACgvQexgAAAA=");
        assertEquals(1, result.size());
        assertEquals("sample input", result.get(0));
    }

    @Test(expected = IllegalArgumentException.class)
    public void newClientNullConfig() {
        DynamoSupport dynamoSupport = new DynamoSupport(gZip);
        dynamoSupport.newClient(null);
    }

    @Test
    public void newClientNullRegion() {
        final Logger rootLogger = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(Level.INFO);

        Logger dynamoSupportLogger = (Logger) LoggerFactory.getLogger(DynamoSupport.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        dynamoSupportLogger.addAppender(listAppender);

        DynamoSupport dynamoSupport = spy(new DynamoSupport(gZip));
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        AmazonDynamoDB actualResult = dynamoSupport.newClient(dynamoDbConfig);
        List<ILoggingEvent> logsList = listAppender.list;
        assertNotNull(actualResult);
        assertEquals("Created client with default region endpoint and signing region", logsList.get(0).getMessage());
    }

    @Test
    public void newClientEastRegion() {
        final Logger rootLogger = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(Level.INFO);

        Logger dynamoSupportLogger = (Logger) LoggerFactory.getLogger(DynamoSupport.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        dynamoSupportLogger.addAppender(listAppender);

        DynamoSupport dynamoSupport = spy(new DynamoSupport(gZip));
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        dynamoDbConfig.setRegionEndpoint("http://localhost:8000");
        dynamoDbConfig.setSigningRegion("us-west-2");
        AmazonDynamoDB actualResult = dynamoSupport.newClient(dynamoDbConfig);
        List<ILoggingEvent> logsList = listAppender.list;
        assertNotNull(actualResult);
        assertEquals(String.format("Created client with region endpoint %s and signing region %s", dynamoDbConfig.getRegionEndpoint(), dynamoDbConfig.getSigningRegion()), logsList.get(0).getMessage());
    }

    @Test
    public void newDynamoDBMapperConfigNoPrefix() {
        DynamoSupport dynamoSupport = spy(new DynamoSupport(gZip));
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        DynamoDBMapperConfig actualResult = dynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);
        assertEquals("_", actualResult.getTableNameOverride().getTableNamePrefix());
    }

    @Test
    public void newDynamoDBMapperConfigWithPrefix() {
        DynamoSupport dynamoSupport = spy(new DynamoSupport(gZip));
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        dynamoDbConfig.setEnvironment("int");
        DynamoDBMapperConfig actualResult = dynamoSupport.newDynamoDBMapperConfig(dynamoDbConfig);
        assertEquals("int_", actualResult.getTableNameOverride().getTableNamePrefix());
    }

    @Test
    public void newMapperNoEnvironment() {
        final Logger rootLogger = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(Level.INFO);

        Logger dynamoSupportLogger = (Logger) LoggerFactory.getLogger(DynamoSupport.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        dynamoSupportLogger.addAppender(listAppender);

        AmazonDynamoDB amazonDynamoDB = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();

        DynamoSupport dynamoSupport = spy(new DynamoSupport(gZip));
        DynamoDBMapper actualResult = dynamoSupport.newMapper(amazonDynamoDB, dynamoDbConfig, dynamoDBMapperConfig);
        List<ILoggingEvent> logsList = listAppender.list;
        assertNotNull(actualResult);
        assertEquals("Created default mapper with no environment prefix", logsList.get(0).getMessage());

    }

    @Test
    public void newMapperWithEnvironment() {
        final Logger rootLogger = (Logger)LoggerFactory.getLogger(Logger.ROOT_LOGGER_NAME);
        rootLogger.setLevel(Level.INFO);

        Logger dynamoSupportLogger = (Logger) LoggerFactory.getLogger(DynamoSupport.class);
        ListAppender<ILoggingEvent> listAppender = new ListAppender<>();
        listAppender.start();
        dynamoSupportLogger.addAppender(listAppender);

        AmazonDynamoDB amazonDynamoDB = mock(AmazonDynamoDB.class);
        DynamoDBMapperConfig dynamoDBMapperConfig = mock(DynamoDBMapperConfig.class);
        DynamoDbConfig dynamoDbConfig = new DynamoDbConfig();
        dynamoDbConfig.setEnvironment("int");

        DynamoSupport dynamoSupport = spy(new DynamoSupport(gZip));
        DynamoDBMapper actualResult = dynamoSupport.newMapper(amazonDynamoDB, dynamoDbConfig, dynamoDBMapperConfig);
        List<ILoggingEvent> logsList = listAppender.list;
        assertNotNull(actualResult);
        assertEquals(String.format("Created mapper with environment prefix '%s_'", dynamoDbConfig.getEnvironment()), logsList.get(0).getMessage());
    }
}