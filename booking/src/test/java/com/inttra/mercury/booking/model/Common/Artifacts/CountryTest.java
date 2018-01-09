package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.TestSupport;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import java.util.Set;

import static org.testng.Assert.*;

public class CountryTest {

    private Validator validator;

    @BeforeMethod
    public void setUp() throws Exception {
        ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @Test
    public void testCountrySize() throws Exception {
        Country country = new Country();

        country.setCountry(TestSupport.genRandomString("",71));
        Set<ConstraintViolation<Country>> constraintViolations = validator.validate(country);
        Assert.assertEquals(1,constraintViolations.size());
    }
}