package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import java.util.List;
import org.junit.Assert;
import org.mockito.Mockito;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class ReferenceValidationsTest {

    private ConfirmPendingMessage confirmPendingMessage;
    private ValidationContext validationContext;
    private ReferenceValidations referenceValidations;

    @BeforeMethod
    public void setUp() throws Exception {
        confirmPendingMessage = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        validationContext = Mockito.mock(ValidationContext.class);
        referenceValidations = new ReferenceValidations();
    }

    @Test
    public void testCheckReferencesTypeLimit_Success() throws Exception {

        // Clear all the reference at the start
        confirmPendingMessage.getReferences().clear();

        // Reference for error 224165
        setReferenceType(BCReferenceType.LocalBookingNumber.toString(), 10);
        setReferenceType(BCReferenceType.BillOfLadingNumber.toString(), 10);
        setReferenceType(BCReferenceType.ContainerReleaseNumber.toString(), 10);

        // Reference for error 215351
        setReferenceType(BCReferenceType.ContractPartyReferenceNumber.toString(), 10);
        setReferenceType(BCReferenceType.VehicleIdentificationNumber.toString(), 10);
        setReferenceType(BCReferenceType.ConsigneeReferenceNumber.toString(), 10);
        setReferenceType(BCReferenceType.FreightForwarderRefNumber.toString(), 10);
        setReferenceType(BCReferenceType.PurchaseOrderNumber.toString(), 10);
        setReferenceType(BCReferenceType.ShipperReferenceNumber.toString(), 10);

        List<ValidationError> errorList = referenceValidations.checkReferencesTypeLimit(confirmPendingMessage, validationContext);

        Assert.assertNotNull(errorList);
        Assert.assertEquals(0, errorList.size());
    }

    @Test
    public void testCheckReferencesTypeLimit_Failure() throws Exception {

        // Clear all the reference at the start
        confirmPendingMessage.getReferences().clear();

        // Reference for error 224165
        setReferenceType(BCReferenceType.LocalBookingNumber.toString(), 15);
        setReferenceType(BCReferenceType.BillOfLadingNumber.toString(), 15);
        setReferenceType(BCReferenceType.ContainerReleaseNumber.toString(), 15);

        // Reference for error 215351
        setReferenceType(BCReferenceType.ContractPartyReferenceNumber.toString(), 10);
        setReferenceType(BCReferenceType.VehicleIdentificationNumber.toString(), 10);
        setReferenceType(BCReferenceType.ConsigneeReferenceNumber.toString(), 20);
        setReferenceType(BCReferenceType.FreightForwarderRefNumber.toString(), 15);
        setReferenceType(BCReferenceType.PurchaseOrderNumber.toString(), 10);
        setReferenceType(BCReferenceType.ShipperReferenceNumber.toString(), 10);

        List<ValidationError> errorList = referenceValidations.checkReferencesTypeLimit(confirmPendingMessage, validationContext);

        Assert.assertNotNull(errorList);
        Assert.assertEquals(2, errorList.size());
        Assert.assertEquals(ReferenceValidations.getERROR_224165(), errorList.get(0).getCode());
        Assert.assertEquals(ReferenceValidations.getERROR_215351(), errorList.get(1).getCode());
    }

    private void setReferenceType(String referenceType, int count) {
        for (int index = 0; index < count; index++) {
            confirmPendingMessage.getReferences().add(BCReference.builder()
                .referenceType(referenceType)
                .referenceValue(TestSupport.genRandomString("REFERECE_VAL_"))
                .build());
        }
    }

  @Test
  public void testCarrierBookingNumberMustExist_Success() throws Exception {
      // Clear all the reference at the start
      confirmPendingMessage.getReferences().clear();

      // Reference for error 224160
      setReferenceType(BCReferenceType.BookingNumber.toString(), 1);
      List<ValidationError> errorList = referenceValidations.carrierBookingNumberMustExist(confirmPendingMessage,validationContext);

      Assert.assertNotNull(errorList);
      Assert.assertEquals(0, errorList.size());
  }

    @Test
    public void testCarrierBookingNumberMustExist_Failure() throws Exception {
        // Clear all the reference at the start
        confirmPendingMessage.getReferences().clear();
        confirmPendingMessage.getReferences().add(BCReference.builder()
            .referenceType(BCReferenceType.BookingNumber.toString())
            .build());
        List<ValidationError> errorList = referenceValidations.carrierBookingNumberMustExist(confirmPendingMessage,validationContext);

        Assert.assertNotNull(errorList);
        Assert.assertEquals(1, errorList.size());
        Assert.assertEquals(ReferenceValidations.getERROR_224160(), errorList.get(0).getCode());
    }
}
