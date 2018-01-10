package com.inttra.mercury.booking.model.INTTRABookingRequest.Artifacts;

import com.inttra.mercury.booking.TestSupport;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import javax.validation.ConstraintViolation;
import javax.validation.Validation;
import javax.validation.Validator;
import javax.validation.ValidatorFactory;

import java.util.Set;

import static org.junit.Assert.*;

public class BRTransactionPartyTest {

  private Validator validator;

  @Before
  public void setUp() throws Exception {
    ValidatorFactory validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @After
  public void tearDown() throws Exception {}

  @Test
  public void getPartyINTTRACompanyId() {
    BRTransactionParty brTransactionParty = new BRTransactionParty();
    brTransactionParty.setPartyINTTRACompanyId(TestSupport.genRandomString("",36));
    Set<ConstraintViolation<BRTransactionParty>> constraintViolations = validator.validate(brTransactionParty);
    Assert.assertEquals(1,constraintViolations.size());
    Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("partyINTTRACompanyId"));
  }

  @Test
  public void getPartyAlias() {
      BRTransactionParty brTransactionParty = new BRTransactionParty();
      brTransactionParty.setPartyAlias(TestSupport.genRandomString("",36));
      Set<ConstraintViolation<BRTransactionParty>> constraintViolations = validator.validate(brTransactionParty);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("partyAlias"));
  }

  @Test
  public void getPartyName() {
      BRTransactionParty brTransactionParty = new BRTransactionParty();
      brTransactionParty.setPartyName(TestSupport.genRandomString("",36));
      Set<ConstraintViolation<BRTransactionParty>> constraintViolations = validator.validate(brTransactionParty);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("partyName"));
  }

  @Test
  public void getDunsNumber() {
      BRTransactionParty brTransactionParty = new BRTransactionParty();
      brTransactionParty.setDunsNumber(TestSupport.genRandomString("",36));
      Set<ConstraintViolation<BRTransactionParty>> constraintViolations = validator.validate(brTransactionParty);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("dunsNumber"));
  }

  @Test
  public void getPassThroughCode() {
      BRTransactionParty brTransactionParty = new BRTransactionParty();
      brTransactionParty.setPassThroughCode(TestSupport.genRandomString("",36));
      Set<ConstraintViolation<BRTransactionParty>> constraintViolations = validator.validate(brTransactionParty);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("passThroughCode"));
  }
}