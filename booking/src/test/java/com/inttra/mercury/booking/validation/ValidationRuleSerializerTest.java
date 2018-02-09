package com.inttra.mercury.booking.validation;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.util.JsonSupport;

public class ValidationRuleSerializerTest {

    @Test
    public void testSerialize() throws Exception {
    	ValidationRule rule = ValidationSupport::mustBeJsr303Valid;
    	String serialized = JsonSupport.newObjectMapper().writeValueAsString(rule);
    	Assert.assertNotNull(serialized);
    	Assert.assertTrue(serialized.contains("mustBeJsr303Valid"));
    }


}
