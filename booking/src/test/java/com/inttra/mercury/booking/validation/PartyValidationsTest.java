package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class PartyValidationsTest {

  private Validator validator;

  @Before
  public void setUp() throws Exception {
    ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @After
  public void tearDown() throws Exception {}

  @Test
  public void checkPartyRoleCount() {}

  @Test
  public void checkInformationContactPhoneLength() {

      /*Booking booking = Mockito.mock(Booking.class);
      BookingDao bookingDao = Mockito.mock(BookingDao.class);
      PartyValidations partyValidations = Mockito.mock(PartyValidations.class);
      Contract input = Mockito.mock(BookingRequestContract.class);
    Contact contact = new Contact();
    contact.setContactType(ContactType.InformationContact);
    List<String> phones = new ArrayList<>();
    phones.add(TestSupport.genRandomString("",513));
    phones.add(TestSupport.genRandomString("",513));
    phones.add(TestSupport.genRandomString("",513));
    contact.setPhones(phones);
    Set<ConstraintViolation<Contact>> constraintViolations = validator.validate(contact);
    Assert.assertEquals(1,constraintViolations.size());*/
  }

  @Test
  public void checkNotificationContactEmailLength() {}

  @Test
  public void checkInformationContactFaxLength() {}

  @Test
  public void checkInformationContactEmailLength() {}

  @Test
  public void checkShipperFreightForwarder() {}
}