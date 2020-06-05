package com.inttra.mercury.vas.dynamodb;

import com.inttra.mercury.dynamo.util.DynamoSupport;
import com.inttra.mercury.dynamo.util.DynamoSupportException;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

public class InttraValueAddedServiceResponseConverterTest {
    @Mocked
    private DynamoSupport dynamoSupport;

    private InttraValueAddedServiceResponseConverter inttraValueAddedServiceResponseConverter;

    @Before
    public void setup() {
        inttraValueAddedServiceResponseConverter = new InttraValueAddedServiceResponseConverter(dynamoSupport);
    }

    @Test
    public void convertWithNullValueAddedServiceResponse() {
        String expectedResult = null;
        ValueAddedServiceResponse inttraResponse = null;
        new Expectations() {{
            dynamoSupport.objectToString(inttraResponse);
            result = expectedResult;
        }};
        String actualResult = inttraValueAddedServiceResponseConverter.convert(inttraResponse);
        assertNull(actualResult);
    }

    @Test
    public void convertWithValueAddedServiceResponse() {
        String expectedResult = "test";
        ValueAddedServiceResponse inttraResponse = new ValueAddedServiceResponse();
        new Expectations() {{
            dynamoSupport.objectToString(inttraResponse);
            result = expectedResult;
        }};
        String actualResult = inttraValueAddedServiceResponseConverter.convert(inttraResponse);
        assertEquals(expectedResult, actualResult);
    }

    @Test(expected = DynamoSupportException.class)
    public void convertWithException() {
        ValueAddedServiceResponse inttraResponse = new ValueAddedServiceResponse();
        new Expectations() {{
            dynamoSupport.objectToString(inttraResponse);
            result = new DynamoSupportException("mocked error");
        }};
        inttraValueAddedServiceResponseConverter.convert(inttraResponse);
        fail("should have thrown an exception");
    }

    @Test
    public void unconvertWithNullValueAddedServiceResponse() {
        ValueAddedServiceResponse expectedResult = null;
        String data = null;
        new Expectations() {{
            dynamoSupport.stringToObject(data);
            result = expectedResult;
        }};
        ValueAddedServiceResponse actualResult = inttraValueAddedServiceResponseConverter.unconvert(data);
        assertNull(actualResult);
    }

    @Test
    public void unconvertWithValueAddedServiceResponse() {
        ValueAddedServiceResponse expectedResult = new ValueAddedServiceResponse();
        String data = "test";
        new Expectations() {{
            dynamoSupport.stringToObject(data);
            result = expectedResult;
        }};
        ValueAddedServiceResponse actualResult = inttraValueAddedServiceResponseConverter.unconvert(data);
        assertEquals(expectedResult, actualResult);
    }

    @Test(expected = DynamoSupportException.class)
    public void unconvertWithException() {
        String data = "test";
        new Expectations() {{
            dynamoSupport.stringToObject(data);
            result = new DynamoSupportException("mocked error");
        }};
        inttraValueAddedServiceResponseConverter.unconvert(data);
        fail("should have thrown an exception");
    }
    
}