package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import java.util.Set;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;

public class LocationTest {

    private Validator validator;
    private MessageSupport messages;

    @BeforeMethod
    public void setUp() throws Exception {
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
        messages = new MessageSupport("ValidationSupport");
    }

    @Test
    public void testCityMaxLength() throws Exception {
        Location location = new Location();
        //greater than 256 fails
        location.setCity(TestSupport.genRandomString("",257));
        Set<ConstraintViolation<Location>> constraintViolations = validator.validate(location);
        for (ConstraintViolation<Location> constraintViolation : constraintViolations) {
            String key = constraintViolation.getMessageTemplate().replaceAll("(\\{)|(\\})", "");
            ValidationError error = ValidationError.builder(messages, key).constraintViolation(constraintViolation).build();
            ValidationContext validationContext = Mockito.mock(ValidationContext.class);
            Mockito.when(validationContext.getLocale()).thenCallRealMethod();
            error.calcMessage(Mockito.mock(Contract.class), validationContext);
            Assert.assertTrue(error.getMessage().contains("city"));
            Assert.assertTrue(error.getMessage().contains("must be between"));
            System.out.println(error.getMessage().toString());
        }
    }

    @Test
    public void testSubdivisionMaxLength() throws Exception {
        Location location = new Location();
        //greater than 70 fails
        location.setSubdivision(TestSupport.genRandomString("",71));
        Set<ConstraintViolation<Location>> constraintViolations = validator.validate(location);
        Assert.assertEquals(1,constraintViolations.size());
        Assert.assertEquals("subdivision",constraintViolations.iterator().next().getPropertyPath().toString());
        for (ConstraintViolation<Location> constraintViolation : constraintViolations) {
            String key = constraintViolation.getMessageTemplate().replaceAll("(\\{)|(\\})", "");
            ValidationError error = ValidationError.builder(messages, key).constraintViolation(constraintViolation).build();
            ValidationContext validationContext = Mockito.mock(ValidationContext.class);
            Mockito.when(validationContext.getLocale()).thenCallRealMethod();
            error.calcMessage(Mockito.mock(Contract.class), validationContext);
            Assert.assertTrue(error.getMessage().contains("subdivision"));
            Assert.assertTrue(error.getMessage().contains("must be between"));
            System.out.println(error.getMessage().toString());
        }
    }

}