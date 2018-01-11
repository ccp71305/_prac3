package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.util.MessageSupport;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationRule;
import com.inttra.mercury.booking.validation.ValidationSupport;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;
import javax.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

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
        List<ValidationError> errors = new ArrayList<ValidationError>();
        for (ConstraintViolation<Location> constraintViolation : constraintViolations) {
            String key = constraintViolation.getMessageTemplate().replaceAll("(\\{)|(\\})", "");
            String message =
                    messages.resolveMessage(
                            key,
                            MessageSupport.newELContext(
                                    "input",
                                    location,
                                    "path",
                                    constraintViolation.getPropertyPath(),
                                    "value",
                                    constraintViolation.getInvalidValue(),
                                    "constraintDescriptor",
                                    constraintViolation.getConstraintDescriptor()));
            errors.add(new ValidationError(key, message));
        }
        Assert.assertEquals(1, errors.size());
        Assert.assertTrue(errors.iterator().next().getMessage().contains("city"));
        Assert.assertTrue(errors.iterator().next().getMessage().contains("must be between"));
        System.out.println(errors.iterator().next().getMessage().toString());
    }

    @Test
    public void testSubdivisionMaxLength() throws Exception {
        Location location = new Location();
        //greater than 70 fails
        location.setSubdivision(TestSupport.genRandomString("",71));
        Set<ConstraintViolation<Location>> constraintViolations = validator.validate(location);
        Assert.assertEquals(1,constraintViolations.size());
        Assert.assertEquals("subdivision",constraintViolations.iterator().next().getPropertyPath().toString());
        List<ValidationError> errors = new ArrayList<ValidationError>();
        for (ConstraintViolation<Location> constraintViolation : constraintViolations) {
            String key = constraintViolation.getMessageTemplate().replaceAll("(\\{)|(\\})", "");
            String message =
                    messages.resolveMessage(
                            key,
                            MessageSupport.newELContext(
                                    "input",
                                    location,
                                    "path",
                                    constraintViolation.getPropertyPath(),
                                    "value",
                                    constraintViolation.getInvalidValue(),
                                    "constraintDescriptor",
                                    constraintViolation.getConstraintDescriptor()));
            errors.add(new ValidationError(key, message));
            Assert.assertEquals(1, errors.size());
            Assert.assertTrue(errors.iterator().next().getMessage().contains("subdivision"));
            Assert.assertTrue(errors.iterator().next().getMessage().contains("must be between"));
            System.out.println(errors.iterator().next().getMessage().toString());
        }
    }

  @AfterMethod
  public void tearDown() throws Exception {}
}