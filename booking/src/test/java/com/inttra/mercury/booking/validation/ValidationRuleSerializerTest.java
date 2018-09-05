package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.util.JsonSupport;
import org.testng.Assert;
import org.testng.annotations.Test;

public class ValidationRuleSerializerTest {

    @Test
    public void testSerialize() throws Exception {
    	ValidationRule<Contract> rule = ValidationSupport::mustBeJsr303Valid;
    	String serialized = JsonSupport.OBJECT_MAPPER.writeValueAsString(rule);
    	Assert.assertNotNull(serialized);
    	Assert.assertTrue(serialized.contains("mustBeJsr303Valid"));
    }


}
