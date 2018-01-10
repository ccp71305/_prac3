package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.TestSupport;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import java.util.Set;

import static org.junit.Assert.*;

public class ContactTest {

  private Validator validator;

  @Before
  public void setUp() throws Exception {
    ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @Test
  public void getName() {
      Contact contact = new Contact();
      contact.setName(TestSupport.genRandomString("",35));
      Set<ConstraintViolation<Contact>> constraintViolations = validator.validate(contact);
      Assert.assertEquals(1,constraintViolations.size());
  }
}