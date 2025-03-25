package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.TestSupport;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

public class AddressTest {

  private Validator validator;

  @BeforeEach
  public void setUp() throws Exception {
    ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterEach
  public void tearDown() throws Exception {}

  @Test
  public void getUnstructuredAddress01() {
    Address address = new Address();
    address.setUnstructuredAddress01(TestSupport.genRandomString(TestSupport.genRandomString("",36)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("Address01"));
  }

  @Test
  public void getUnstructuredAddress02() {
    Address address = new Address();
    address.setUnstructuredAddress02(TestSupport.genRandomString(TestSupport.genRandomString("",36)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("Address02"));
  }

  @Test
  public void getUnstructuredAddress03() {
    Address address = new Address();
    address.setUnstructuredAddress03(TestSupport.genRandomString(TestSupport.genRandomString("",36)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("Address03"));
  }

  @Test
  public void getUnstructuredAddress04() {
    Address address = new Address();
    address.setUnstructuredAddress04(TestSupport.genRandomString(TestSupport.genRandomString("",36)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("Address04"));
  }

  @Test
  public void getStreet01() {
    Address address = new Address();
    address.setStreet01(TestSupport.genRandomString(TestSupport.genRandomString("",36)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("street01"));
  }

  @Test
  public void getStreet02() {
    Address address = new Address();
    address.setStreet02(TestSupport.genRandomString(TestSupport.genRandomString("",36)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("street02"));
  }

  @Test
  public void getCity() {
    Address address = new Address();
    address.setCity(TestSupport.genRandomString(TestSupport.genRandomString("",36)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("city"));
  }

  @Test
  public void getState() {
    Address address = new Address();
    address.setState(TestSupport.genRandomString(TestSupport.genRandomString("",71)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("state"));
  }

  @Test
  public void getPostalCode() {
    Address address = new Address();
    address.setPostalCode(TestSupport.genRandomString(TestSupport.genRandomString("",18)));
    Set<ConstraintViolation<Address>> constraintViolations = validator.validate(address);
    Assertions.assertEquals(1,constraintViolations.size());
    Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("postalCode"));
  }
}