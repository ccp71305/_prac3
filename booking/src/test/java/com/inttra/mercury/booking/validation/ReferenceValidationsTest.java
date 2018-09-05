package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.Assert.*;

public class ReferenceValidationsTest {

  private BookingRequestContract bookingRequestContract;
  private ReferenceValidations referenceValidations;

  @Before
  public void setUp() {
    bookingRequestContract = new BookingRequestContract();
    referenceValidations = new ReferenceValidations();
  }

  @Test
  public void checkNotBothExistContractNumberTarrifNumber() {
    BRReference brReferenceContractNumber = new BRReference();
    brReferenceContractNumber.setReferenceType(BRReferenceType.ContractNumber);
    BRReference brReferenceTariffNumber = new BRReference();
    brReferenceTariffNumber.setReferenceType(BRReferenceType.FreightTariffNumber);
    List<BRReference> brReferences = new ArrayList<>();
    brReferences.add(brReferenceContractNumber);
    brReferences.add(brReferenceTariffNumber);
    bookingRequestContract.setReferences(brReferences);
    List<ValidationError> errors =
            referenceValidations.checkNotBothExistContractNumberTarrifNumber(bookingRequestContract, null);
    Assert.assertNotNull(errors);
    errors = errors.stream().filter(p -> p.getCode().equals("200061")).collect(Collectors.toList());
    Assert.assertEquals(errors.size(), 1);
  }
}