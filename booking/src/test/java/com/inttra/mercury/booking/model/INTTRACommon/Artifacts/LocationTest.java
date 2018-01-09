package com.inttra.mercury.booking.model.INTTRACommon.Artifacts;

import com.inttra.mercury.booking.model.Common.Artifacts.Country;
import com.inttra.mercury.booking.validation.ValidationContext;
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
import java.util.Set;

public class LocationTest {

    private static Validator validator;

    @BeforeMethod
    public void setUp() throws Exception {
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Test
    public void testCityMaxLength() throws Exception {
        Location location = new Location();
        //greater than 256 fails
        location.setCity("1234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678123456781234567812345678X");
        Set<ConstraintViolation<Location>> constraintViolations = validator.validate(location);
        Assert.assertEquals(1,constraintViolations.size());
    }

    @Test
    public void testSubdivisionMaxLength() throws Exception {
        Location location = new Location();
        //greater than 70 fails
        location.setSubdivision("1234567890123456789012345678901234567890123456789012345678901234567890X");
        Set<ConstraintViolation<Location>> constraintViolations = validator.validate(location);
        Assert.assertEquals(1,constraintViolations.size());
    }

  @AfterMethod
  public void tearDown() throws Exception {}
}