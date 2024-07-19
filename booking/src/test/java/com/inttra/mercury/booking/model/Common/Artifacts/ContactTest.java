package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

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
      contact.setName(TestSupport.genRandomString("",36));
      contact.setContactType(ContactType.InformationContact);
      Set<ConstraintViolation<Contact>> constraintViolations = validator.validate(contact);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("name"));
  }
}