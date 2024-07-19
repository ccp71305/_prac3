package com.inttra.mercury.booking.model.request.artifacts;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import java.util.Set;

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
    TransactionParty brTransactionParty = new TransactionParty();
    brTransactionParty.setPartyRole(PartyRole.Shipper.toString());
    brTransactionParty.setPartyINTTRACompanyId(TestSupport.genRandomString("",36));
    Set<ConstraintViolation<TransactionParty>> constraintViolations = validator.validate(brTransactionParty);
    Assert.assertEquals(1,constraintViolations.size());
    Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("partyINTTRACompanyId"));
  }

  @Test
  public void getPartyAlias() {
      TransactionParty brTransactionParty = new TransactionParty();
      brTransactionParty.setPartyRole(PartyRole.Shipper.toString());
      brTransactionParty.setPartyAlias(TestSupport.genRandomString("",36));
      Set<ConstraintViolation<TransactionParty>> constraintViolations = validator.validate(brTransactionParty);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("partyAlias"));
  }

  @Test
  public void getPartyName() {
      TransactionParty brTransactionParty = new TransactionParty();
      brTransactionParty.setPartyRole(PartyRole.Shipper.toString());
      brTransactionParty.setPartyName1(TestSupport.genRandomString("",36));
      Set<ConstraintViolation<TransactionParty>> constraintViolations = validator.validate(brTransactionParty);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("partyName"));
  }

  @Test
  public void getDunsNumber() {
      TransactionParty brTransactionParty = new TransactionParty();
      brTransactionParty.setPartyRole(PartyRole.Shipper.toString());
      brTransactionParty.setDunsNumber(TestSupport.genRandomString("",36));
      Set<ConstraintViolation<TransactionParty>> constraintViolations = validator.validate(brTransactionParty);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("dunsNumber"));
  }

  @Test
  public void getPassThroughCode() {
      TransactionParty brTransactionParty = new TransactionParty();
      brTransactionParty.setPartyRole(PartyRole.Shipper.toString());
      brTransactionParty.setPassThroughCode(TestSupport.genRandomString("",36));
      Set<ConstraintViolation<TransactionParty>> constraintViolations = validator.validate(brTransactionParty);
      Assert.assertEquals(1,constraintViolations.size());
      Assert.assertTrue(constraintViolations.iterator().next().getPropertyPath().toString().contains("passThroughCode"));
  }
}