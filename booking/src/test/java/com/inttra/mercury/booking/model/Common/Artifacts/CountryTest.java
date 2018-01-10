package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.TestSupport;
<<<<<<< HEAD
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
=======
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
>>>>>>> Party Entity Validations. Added Test Cases

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import java.util.Set;

<<<<<<< HEAD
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
=======
import static org.junit.Assert.*;

public class CountryTest {

  private Validator validator;

  @Before
  public void setUp() throws Exception {
    ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }
  @After
  public void tearDown() throws Exception {}

  @Test
  public void getCountry() {
    Country country = new Country();
    country.setCountry(TestSupport.genRandomString(TestSupport.genRandomString("",4)));
    Set<ConstraintViolation<Country>> constraintViolations = validator.validate(country);
    Assert.assertEquals(1,constraintViolations.size());
  }
>>>>>>> Party Entity Validations. Added Test Cases
}