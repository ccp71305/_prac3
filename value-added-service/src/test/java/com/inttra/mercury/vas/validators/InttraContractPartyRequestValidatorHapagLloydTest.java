package com.inttra.mercury.vas.validators;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.ws.rs.WebApplicationException;

public class InttraContractPartyRequestValidatorHapagLloydTest {

    @Test
    public void testValidator() {
        InttraContractPartyRequestValidatorHapagLloyd validatorHapagLloyd = new InttraContractPartyRequestValidatorHapagLloyd();

        try {
            validatorHapagLloyd.validate(null, null, null);
        } catch (WebApplicationException we) {
            assertTrue(we.getMessage().contains("SCAC Code cannot be empty or Null"));
            assertTrue(we.getMessage().contains("Contract/Tariff Number cannot be empty or Null"));
        }

        try {
            validatorHapagLloyd.validate("HLCUT", " ", null);
        } catch (WebApplicationException we) {
            assertTrue(we.getMessage().contains("Invalid SCAC Code length"));
            assertTrue(we.getMessage().contains("Invalid Contract/Tariff Number"));
        }

        try {
            validatorHapagLloyd.validate("HLC UT", "ABCD", null);
        } catch (WebApplicationException we) {
            assertTrue(we.getMessage().contains("Invalid SCAC Code length"));
        }

    validatorHapagLloyd.validate("HLCU", "123456", null);
    assertTrue(true, "Validation did not throw any exceptions");
    }

}
