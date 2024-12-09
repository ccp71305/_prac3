package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ReferenceValidationsTest {

  private BookingRequestContract bookingRequestContract;
  private ReferenceValidations referenceValidations;

  @BeforeEach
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
    Assertions.assertNotNull(errors);
    errors = errors.stream().filter(p -> p.getCode().equals("200061")).collect(Collectors.toList());
    Assertions.assertEquals(errors.size(), 1);
  }

  @Test
  public void checkReferenceLengthTest_uniqueConsignmentNumber_invalid() {
    BRReference reference = new BRReference();
    reference.setReferenceType(BRReferenceType.UniqueConsignmentNumber);
    reference.setReferenceValue("123456789123456789123456789123456789123456789123456789"); //>45
    List<BRReference> brReferences = new ArrayList<>();
    brReferences.add(reference);
    bookingRequestContract.setReferences(brReferences);
    List<ValidationError> errors =
            referenceValidations.checkReferenceLength(bookingRequestContract,null);
    Assertions.assertNotNull(errors);
    errors = errors.stream().filter(p -> p.getCode().equals("999990")).collect(Collectors.toList());
    Assertions.assertEquals(errors.size(), 1);
  }

  @Test
  public void checkReferenceLengthTest_canadianCargoControlNumber_invalid() {
    BRReference reference = new BRReference();
    reference.setReferenceType(BRReferenceType.CanadianCargoControlNumber);
    reference.setReferenceValue("123456789123456789123456789123456789123456789123456789"); //>45
    List<BRReference> brReferences = new ArrayList<>();
    brReferences.add(reference);
    bookingRequestContract.setReferences(brReferences);
    List<ValidationError> errors =
            referenceValidations.checkReferenceLength(bookingRequestContract,null);
    Assertions.assertNotNull(errors);
    errors = errors.stream().filter(p -> p.getCode().equals("999990")).collect(Collectors.toList());
    Assertions.assertEquals(errors.size(), 1);
  }

  @Test
  public void checkReferenceLengthTest_bookingNumber_invalid() {
    BRReference reference = new BRReference();
    reference.setReferenceType(BRReferenceType.BookingNumber);
    reference.setReferenceValue("1234567890123456789012345678901234567890"); //>30
    List<BRReference> brReferences = new ArrayList<>();
    brReferences.add(reference);
    bookingRequestContract.setReferences(brReferences);
    List<ValidationError> errors =
            referenceValidations.checkReferenceLength(bookingRequestContract,null);
    Assertions.assertNotNull(errors);
    errors = errors.stream().filter(p -> p.getCode().equals("999990")).collect(Collectors.toList());
    Assertions.assertEquals(errors.size(), 1);
  }

  @Test
  public void checkReferenceLengthTest_random_invalid() {
    BRReference reference = new BRReference();
    reference.setReferenceType(BRReferenceType.PurchaseOrderNumber);//random
    reference.setReferenceValue("1234567890123456789012345678901234567890"); //>35
    List<BRReference> brReferences = new ArrayList<>();
    brReferences.add(reference);
    bookingRequestContract.setReferences(brReferences);
    List<ValidationError> errors =
            referenceValidations.checkReferenceLength(bookingRequestContract,null);
    Assertions.assertNotNull(errors);
    errors = errors.stream().filter(p -> p.getCode().equals("999990")).collect(Collectors.toList());
    Assertions.assertEquals(errors.size(), 1);
  }
}