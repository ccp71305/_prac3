package com.inttra.mercury.vas.validators;

import org.junit.Assert;
import org.junit.Test;

import javax.ws.rs.WebApplicationException;

public class InttraContractPartyRequestValidatorHapagLloydTest {

    private InttraContractPartyRequestValidatorHapagLloyd validatorHapagLloyd;

    @Test
    public void testValidator() {
        validatorHapagLloyd = new InttraContractPartyRequestValidatorHapagLloyd();

        try {
            validatorHapagLloyd.validate(null, null, null);
        } catch (WebApplicationException we) {
            Assert.assertTrue(we.getMessage().contains("SCAC Code cannot be empty or Null"));
            Assert.assertTrue(we.getMessage().contains("Contract/Tariff Number cannot be empty or Null"));
        }

        try {
            validatorHapagLloyd.validate("HLCUT", " ", null);
        } catch (WebApplicationException we) {
            Assert.assertTrue(we.getMessage().contains("Invalid SCAC Code length"));
            Assert.assertTrue(we.getMessage().contains("Invalid Contract/Tariff Number"));
        }

        try {
            validatorHapagLloyd.validate("HLC UT", "ABCD", null);
        } catch (WebApplicationException we) {
            Assert.assertTrue(we.getMessage().contains("Invalid SCAC Code length"));
        }

        validatorHapagLloyd.validate("HLCU", "123456", null);
        Assert.assertTrue("Validation did not throw any exceptions", true);
    }

}
