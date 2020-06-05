package com.inttra.mercury.vas.dynamodb;

import com.inttra.mercury.dynamo.util.DynamoSupport;
import com.inttra.mercury.dynamo.util.DynamoSupportException;
import com.inttra.mercury.vas.model.cma.Cargo;
import mockit.Expectations;
import mockit.Mocked;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

public class CarrierResponseConverterTest {
    @Mocked
    private DynamoSupport dynamoSupport;

    private CarrierResponseConverter carrierResponseConverter;

    @Before
    public void setup() {
        carrierResponseConverter = new CarrierResponseConverter(dynamoSupport);
    }

    @Test
    public void convertWithNullObject() {
        String expectedResult = null;
        Cargo cargo = null;
        new Expectations() {{
            dynamoSupport.objectToString(cargo);
            result = expectedResult;
        }};
        String actualResult = carrierResponseConverter.convert(cargo);
        assertNull(actualResult);
    }

    @Test
    public void convertWithObject() {
        String expectedResult = "test";
        Cargo cargo = new Cargo();
        new Expectations() {{
            dynamoSupport.objectToString(cargo);
            result = expectedResult;
        }};
        String actualResult = carrierResponseConverter.convert(cargo);
        assertEquals(expectedResult, actualResult);
    }

    @Test(expected = DynamoSupportException.class)
    public void convertWithException() {
        Cargo cargo = new Cargo();
        new Expectations() {{
            dynamoSupport.objectToString(cargo);
            result = new DynamoSupportException("mocked error");
        }};
        carrierResponseConverter.convert(cargo);
        fail("should have thrown an exception");
    }

    @Test
    public void unconvertWithNullObject() {
        Cargo expectedResult = null;
        String data = null;
        new Expectations() {{
            dynamoSupport.stringToObject(data);
            result = expectedResult;
        }};
        Cargo actualResult = (Cargo)carrierResponseConverter.unconvert(data);
        assertNull(actualResult);
    }

    @Test
    public void unconvertWithObject() {
        Cargo expectedResult = new Cargo();
        String data = "test";
        new Expectations() {{
            dynamoSupport.stringToObject(data);
            result = expectedResult;
        }};
        Cargo actualResult = (Cargo)carrierResponseConverter.unconvert(data);
        assertEquals(expectedResult, actualResult);
    }

    @Test(expected = DynamoSupportException.class)
    public void unconvertWithException() {
        String data = "test";
        new Expectations() {{
            dynamoSupport.stringToObject(data);
            result = new DynamoSupportException("mocked error");
        }};
        carrierResponseConverter.unconvert(data);
        fail("should have thrown an exception");
    }
}