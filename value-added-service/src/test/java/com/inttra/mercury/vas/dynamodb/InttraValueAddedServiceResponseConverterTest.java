package com.inttra.mercury.vas.dynamodb;

import com.inttra.mercury.dynamo.util.DynamoSupport;
import com.inttra.mercury.dynamo.util.DynamoSupportException;
import com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

// ...existing code...

public class InttraValueAddedServiceResponseConverterTest {
      private static DynamoSupport dynamoSupport;

    private static InttraValueAddedServiceResponseConverter inttraValueAddedServiceResponseConverter;


    @BeforeAll
    public static void setup() throws Exception {
        inttraValueAddedServiceResponseConverter = new InttraValueAddedServiceResponseConverter();
       // setFinal(InttraValueAddedServiceResponseConverter.class.getDeclaredField("dynamoSupport"), dynamoSupport);
    }

    static void setFinal(Field field, Object newValue) throws Exception {
       /* Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(field, field.getModifiers() & ~Modifier.FINAL);*/

        // set field to new value
        field.setAccessible(true);
        field.set(null, newValue);
    }

    @Test
    public void convertWithNullValueAddedServiceResponse() {
        String expectedResult = null;
        ValueAddedServiceResponse inttraResponse = null;
        String actualResult = inttraValueAddedServiceResponseConverter.convert(inttraResponse);
        assertNull(actualResult);
    }

    @Test
    public void convertWithValueAddedServiceResponse() {
        String expectedResult = "com.inttra.mercury.vas.model.inttra.ValueAddedServiceResponse:{\"id\":null,\"carrierUniqueResponseId\":null,\"valueAddedServiceProducts\":null}";
        ValueAddedServiceResponse inttraResponse = new ValueAddedServiceResponse();
        String actualResult = inttraValueAddedServiceResponseConverter.convert(inttraResponse);
        assertEquals(expectedResult, actualResult);
    }

    @Test
    public void unconvertWithNullValueAddedServiceResponse() {
        String data = null;
        ValueAddedServiceResponse actualResult = inttraValueAddedServiceResponseConverter.unconvert(data);
        assertNull(actualResult);
    }

    @Test
    public void unconvertWithException() {
        String data = "test";
        assertThrows(DynamoSupportException.class, () -> inttraValueAddedServiceResponseConverter.unconvert(data));
    }

}