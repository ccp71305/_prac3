package com.inttra.mercury.booking.model.Common.Artifacts;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Types.ContactType;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

public class ContactTest {

  private Validator validator;

  @BeforeEach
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
      Assertions.assertEquals(1,constraintViolations.size());
      Assertions.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("name"));
  }
}