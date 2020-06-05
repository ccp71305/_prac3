package com.inttra.mercury.dynamo.util;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.google.common.base.Strings;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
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
            fail("Exception should eb thrown");
        } catch (DynamoSupportException e) {
            assertEquals("Input string could not be split into two element array. Found 1 for input bad", e.getMessage());
        }
    }

    @Test
    public void stringToObjectInvalidLargeInputMissingPipe() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("1bad");
            fail("Exception should eb thrown");
        } catch (DynamoSupportException e) {
            assertEquals("Expected 2 elements with compressed input but found 1, for input 1bad", e.getMessage());
        }
    }

    @Test
    public void stringToObjectInvalidLargeInputMissingColon() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("1|bad");
            fail("Exception should eb thrown");
        } catch (DynamoSupportException e) {
            assertEquals("Input string could not be split into two element array. Found 1 for input 1|bad", e.getMessage());;
        }
    }

    @Test
    public void stringToObjectInvalidLargeInputGzipFailure() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("1|bad:bad");
            fail("Exception should eb thrown");
        } catch (DynamoSupportException e) {
            assertEquals("Input is not a GZIP compressed. Could not decompress", e.getMessage());
        }
    }

    @Test
    public void stringToObjectInvalidLargeInputDecodeFailure() {
        try {
            DynamoSupport dynamoSupport = new DynamoSupport(gZip);
            dynamoSupport.stringToObject("1|bad:");
            fail("Exception should eb thrown");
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
            fail("Exception should eb thrown");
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

}