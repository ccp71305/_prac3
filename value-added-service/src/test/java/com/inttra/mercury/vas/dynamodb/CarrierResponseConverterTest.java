package com.inttra.mercury.vas.dynamodb;

import com.inttra.mercury.dynamo.util.DynamoSupport;
import com.inttra.mercury.dynamo.util.DynamoSupportException;
import com.inttra.mercury.vas.model.cma.Cargo;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;

public class CarrierResponseConverterTest {

    private CarrierResponseConverter carrierResponseConverter;

    @Before
    public void setup() {
        carrierResponseConverter = new CarrierResponseConverter();
    }

    @Test
    public void convertWithNullObject() {
        String expectedResult = null;
        Cargo cargo = null;
        String actualResult = carrierResponseConverter.convert(cargo);
        assertNull(actualResult);
    }

    @Test
    public void convertWithObject() {
        String expectedResult = "com.inttra.mercury.vas.model.cma.Cargo:{\"equipmentSizeType\":null,\"equipmentIsoCode\":null,\"equipmentGroupIsoCode\":null,\"numberOfPackages\":null,\"commodityCode\":null,\"totalNetWeight\":null,\"weightUom\":null,\"volume\":null,\"volumeUom\":null,\"hazardous\":null,\"oversize\":null,\"reefer\":null,\"shipperOwnedContainer\":null}";
        Cargo cargo = new Cargo();
        String actualResult = carrierResponseConverter.convert(cargo);
        assertEquals(expectedResult, actualResult);
    }

    @Test()
    public void convertWithException() {
        Cargo cargo = new Cargo();
        try {
            carrierResponseConverter.convert(cargo);
        }catch(DynamoSupportException e) {
            assertEquals("mocked error", e.getMessage());
        }
    }

    @Test
    public void unconvertWithNullObject() {
        Cargo expectedResult = null;
        String data = null;
        Cargo actualResult = (Cargo) carrierResponseConverter.unconvert(data);
        assertNull(actualResult);
    }

    @Test(expected = DynamoSupportException.class)
    public void unconvertWithException() {
        String data = "test";
        carrierResponseConverter.unconvert(data);
        fail("should have thrown an exception");
    }
}