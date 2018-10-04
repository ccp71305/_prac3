package com.inttra.mercury.booking.inbound.confirmation.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.util.CollectionSupport;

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
    
    @Test
    public void testCarrierReferenceNumberMustBeUniqueValid() {
    	
    	String inttraReference = TestSupport.genRandomString("INTTRA_REFERENCE_");
    	String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
    	
    	Booking booking = Mockito.mock(Booking.class);
    	Mockito.when(booking.getInttraReferenceNumber()).thenReturn(inttraReference);
    	Mockito.when(booking.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
    	
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	Mockito.when(context.getBooking()).thenReturn(booking);
    	
    	ConfirmPendingMessage confirm = new ConfirmPendingMessage();
    	confirm.setBookingState(BookingState.CONFIRM);
    	confirm.setCarrierReferenceNumber(carrierReferenceNumber);
    	
        List<ValidationError> errorList = referenceValidations.carrierReferenceNumberMustBeUnique(confirm, context);
        
        Assert.assertNotNull(errorList);
        Assert.assertTrue(errorList.isEmpty());

    }
    
    @Test
    public void testCarrierReferenceNumberMustBeUniqueDiffersFromExisting() {

    	// presumes booking was located by inttra ref, but the message 
    	// contains a different carrier reference # what is on record

    	String inttraReference = TestSupport.genRandomString("INTTRA_REFERENCE_");
    	String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

    	Booking booking = Mockito.mock(Booking.class);
    	Mockito.when(booking.getInttraReferenceNumber()).thenReturn(inttraReference);
    	Mockito.when(booking.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
    	
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	Mockito.when(context.getBooking()).thenReturn(booking);
    	
    	// confirm has a different carrier reference than the booking
    	
    	ConfirmPendingMessage confirm0 = new ConfirmPendingMessage();
    	confirm0.setBookingState(BookingState.CONFIRM);
    	confirm0.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));
    	confirm0.setInttraReference(inttraReference);
    	
        List<ValidationError> errorList0 = referenceValidations.carrierReferenceNumberMustBeUnique(confirm0, context);
        
        Assert.assertNotNull(errorList0);
        Assert.assertEquals(errorList0.size(), 1);
        Assert.assertEquals(errorList0.get(0).getCode(), ReferenceValidations.getERROR_206065());
        
        // confirm has no carrier reference -- this should pass through
        
        ConfirmPendingMessage confirm1 = new ConfirmPendingMessage();
    	confirm1.setBookingState(BookingState.CONFIRM);
    	confirm1.setInttraReference(inttraReference);
        
        List<ValidationError> errorList1 = referenceValidations.carrierReferenceNumberMustBeUnique(confirm1, context);

        Assert.assertNotNull(errorList1);
        Assert.assertEquals(errorList1.size(), 0);

    }

    @Test
    public void testCarrierReferenceNumberMustBeUniqueInvalidAlreadyInUse() {

    	// presumes booking was located by inttra ref and the booking on
    	// record doesn't have a carrier reference number, but the message
    	// *does* container a carrier reference number

    	String inttraReference = TestSupport.genRandomString("INTTRA_REFERENCE_");
    	String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
    	String carrierId = TestSupport.genRandomString("CARRIER_");
    	
    	Booking booking = Mockito.mock(Booking.class);
    	Mockito.when(booking.getInttraReferenceNumber()).thenReturn(inttraReference);
    	Mockito.when(booking.getCarrierId()).thenReturn(carrierId);
    	Mockito.when(booking.calcState()).thenReturn(BookingState.REQUEST);

    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	Mockito.when(context.getBooking()).thenReturn(booking);
    	Mockito.when(context.getCarrier()).thenReturn(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId(carrierId).build());

    	Booking otherBooking = Mockito.mock(Booking.class);
    	Mockito.when(otherBooking.getInttraReferenceNumber()).thenReturn(TestSupport.genRandomString("INTTRA_REFERENCE_"));
    	Mockito.when(otherBooking.getCarrierId()).thenReturn(carrierId);
    	Mockito.when(otherBooking.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
    	Mockito.when(otherBooking.calcState()).thenReturn(BookingState.CONFIRM);
    	
    	BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
    	Mockito.when(bookingLocator.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
    			.thenReturn(CollectionSupport.list(otherBooking));
    	
    	ConfirmPendingMessage pending = new ConfirmPendingMessage();
    	pending.setInttraReference(inttraReference);
    	pending.setCarrierReferenceNumber(carrierReferenceNumber);
    	pending.addTransactionParties(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId(carrierId).build());
    	
    	ReferenceValidations validations = new ReferenceValidations(bookingLocator);
    	
        List<ValidationError> errorList = validations.carrierReferenceNumberMustBeUnique(pending, context);
        
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 1);
        Assert.assertEquals(errorList.get(0).getCode(), ReferenceValidations.getERROR_206065());

    }
}
