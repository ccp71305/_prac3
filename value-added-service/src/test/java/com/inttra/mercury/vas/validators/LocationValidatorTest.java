package com.inttra.mercury.vas.validators;

import com.inttra.mercury.vas.networkservices.geography.GeographyClient;
import com.inttra.mercury.vas.networkservices.geography.model.Geography;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.when;

public class LocationValidatorTest {

    private LocationValidator locationValidator;
    private GeographyClient geographyClient;
    private List<String> errorMessages;

    @BeforeEach
    public void setUp() {
        geographyClient = Mockito.mock(GeographyClient.class);
        locationValidator = new LocationValidator(geographyClient);
        errorMessages = new ArrayList<>();
    }

    @Test
    public void testLocation() {

        locationValidator.validateLocation(null, "Port of Load", errorMessages);
    assertFalse(errorMessages.isEmpty());
    assertEquals(String.format(LocationValidator.IS_REQUIRED, "Port of Load"), errorMessages.get(0));

        errorMessages.clear();
        when(geographyClient.getLocationByUncode("ABCDE")).thenReturn(null);
        locationValidator.validateLocation("ABCDE", "Port of Load", errorMessages);
    assertFalse(errorMessages.isEmpty());
    assertEquals(Integer.valueOf(1), Integer.valueOf(errorMessages.size()));
    assertTrue(errorMessages.contains(String.format(LocationValidator.INVALID_VALUE, "Port of Load", "ABCDE"
    )));

        errorMessages.clear();
        Geography location = new Geography();
        location.setLocationId(1234);
        when(geographyClient.getLocationByUncode("INCOK")).thenReturn(location);
        locationValidator.validateLocation("INCOK", "Port of Load", errorMessages);
    assertTrue(errorMessages.isEmpty());
    }
}
