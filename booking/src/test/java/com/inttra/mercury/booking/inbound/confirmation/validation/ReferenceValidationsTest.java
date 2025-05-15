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

import org.junit.jupiter.api.Assertions;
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

    private void setReferenceType(BCReferenceType referenceType, int count) {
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
        setReferenceType(BCReferenceType.BookingNumber, 1);
        List<ValidationError> errorList = referenceValidations.carrierBookingNumberMustExist(confirmPendingMessage,validationContext);

        Assertions.assertNotNull(errorList);
        Assertions.assertEquals(0, errorList.size());
    }

    @Test
    public void testCarrierBookingNumberMustExist_Failure() throws Exception {
        // Clear all the reference at the start
        confirmPendingMessage.getReferences().clear();
        confirmPendingMessage.getReferences().add(BCReference.builder()
            .referenceType(BCReferenceType.BookingNumber)
            .build());
        List<ValidationError> errorList = referenceValidations.carrierBookingNumberMustExist(confirmPendingMessage,validationContext);

        Assertions.assertNotNull(errorList);
        Assertions.assertEquals(1, errorList.size());
        Assertions.assertEquals(ReferenceValidations.ERROR_224160, errorList.get(0).getCode());
    }
    
    @Test
    public void testCarrierReferenceNumberMustBeUniqueValid() {

    	String inttraReference = TestSupport.genRandomString("INTTRA_REFERENCE_");
    	String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
    	String carrierId = TestSupport.genRandomString("CARRIER_");

    	Booking booking = Mockito.mock(Booking.class);
    	Mockito.when(booking.getInttraReferenceNumber()).thenReturn(inttraReference);
    	Mockito.when(booking.getCarrierId()).thenReturn(carrierId);
    	Mockito.when(booking.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
    	Mockito.when(booking.calcState()).thenReturn(BookingState.PENDING);
    	
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	Mockito.when(context.getBooking()).thenReturn(booking);
    	Mockito.when(context.getCarrier()).thenReturn(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId(carrierId).build());

    	BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
    	Mockito.when(bookingLocator.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.anyString()))
    			.thenReturn(CollectionSupport.list(booking));
    	
    	// confirm with the same carrier ref as before
    	
    	ConfirmPendingMessage confirm0 = new ConfirmPendingMessage();
    	confirm0.setBookingState(BookingState.CONFIRM);
    	confirm0.setCarrierReferenceNumber(carrierReferenceNumber);
    	confirm0.setInttraReference(inttraReference);
    	confirm0.addTransactionParties(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId(carrierId).build());

    	ReferenceValidations validations = new ReferenceValidations(bookingLocator);
    	
        List<ValidationError> errorList0 = validations.carrierReferenceNumberMustBeUnique(confirm0, context);
        
        Assertions.assertNotNull(errorList0);
        Assertions.assertTrue(errorList0.isEmpty());
        
        // confirm with a different, but unused, carrier ref 
        
    	ConfirmPendingMessage confirm1 = new ConfirmPendingMessage();
    	confirm1.setBookingState(BookingState.CONFIRM);
    	confirm1.setCarrierReferenceNumber(TestSupport.genRandomString("CARRIER_REFERENCE_"));
    	confirm1.setInttraReference(inttraReference);
    	confirm1.addTransactionParties(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId(carrierId).build());

        List<ValidationError> errorList1 = validations.carrierReferenceNumberMustBeUnique(confirm1, context);

        Assertions.assertNotNull(errorList1);
        Assertions.assertTrue(errorList1.isEmpty());

        // confirm with same carrier ref, but no inttra ref
        
    	ConfirmPendingMessage confirm2 = new ConfirmPendingMessage();
    	confirm2.setBookingState(BookingState.CONFIRM);
    	confirm2.setCarrierReferenceNumber(carrierReferenceNumber);
    	confirm2.addTransactionParties(TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId(carrierId).build());

        List<ValidationError> errorList2 = validations.carrierReferenceNumberMustBeUnique(confirm2, context);

        Assertions.assertNotNull(errorList2);
        Assertions.assertTrue(errorList2.isEmpty());

    }

    @Test
    public void testCarrierReferenceNumberMustBeUniqueInvalidAlreadyInUse() {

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
        
        Assertions.assertNotNull(errorList);
        Assertions.assertEquals(errorList.size(), 1);
        Assertions.assertEquals(errorList.get(0).getCode(), ReferenceValidations.ERROR_206065);

    }

	@Test
	public void checkReferenceLength_returnsErrorWhenUniqueConsignmentNumberExceedsMaxLength() {
		confirmPendingMessage.getReferences().clear();
		confirmPendingMessage.getReferences().add(BCReference.builder()
				.referenceType(BCReferenceType.UniqueConsignmentNumber)
				.referenceValue("A".repeat(46))
				.build());

		List<ValidationError> errors = referenceValidations.checkReferenceLength(confirmPendingMessage, validationContext);

		Assertions.assertNotNull(errors);
		Assertions.assertEquals(1, errors.size());
		Assertions.assertEquals(ReferenceValidations.ERROR_999990, errors.get(0).getCode());
	}

	@Test
	public void checkReferenceLength_returnsErrorWhenBookingNumberExceedsMaxLength() {
		confirmPendingMessage.getReferences().clear();
		confirmPendingMessage.getReferences().add(BCReference.builder()
				.referenceType(BCReferenceType.BookingNumber)
				.referenceValue("A".repeat(31))
				.build());

		List<ValidationError> errors = referenceValidations.checkReferenceLength(confirmPendingMessage, validationContext);

		Assertions.assertNotNull(errors);
		Assertions.assertEquals(1, errors.size());
		Assertions.assertEquals(ReferenceValidations.ERROR_999990, errors.get(0).getCode());
	}

	@Test
	public void checkReferenceLength_returnsErrorWhenDefaultReferenceExceedsMaxLength() {
		confirmPendingMessage.getReferences().clear();
		confirmPendingMessage.getReferences().add(BCReference.builder()
				.referenceType(BCReferenceType.PurchaseOrderNumber)
				.referenceValue("A".repeat(36))
				.build());

		List<ValidationError> errors = referenceValidations.checkReferenceLength(confirmPendingMessage, validationContext);

		Assertions.assertNotNull(errors);
		Assertions.assertEquals(1, errors.size());
		Assertions.assertEquals(ReferenceValidations.ERROR_999990, errors.get(0).getCode());
	}

	@Test
	public void checkReferenceLength_returnsNoErrorWhenReferenceLengthsAreValid() {
		confirmPendingMessage.getReferences().clear();
		confirmPendingMessage.getReferences().add(BCReference.builder()
				.referenceType(BCReferenceType.UniqueConsignmentNumber)
				.referenceValue("A".repeat(45))
				.build());
		confirmPendingMessage.getReferences().add(BCReference.builder()
				.referenceType(BCReferenceType.BookingNumber)
				.referenceValue("A".repeat(30))
				.build());
		confirmPendingMessage.getReferences().add(BCReference.builder()
				.referenceType(BCReferenceType.PurchaseOrderNumber)
				.referenceValue("A".repeat(35))
				.build());

		List<ValidationError> errors = referenceValidations.checkReferenceLength(confirmPendingMessage, validationContext);

		Assertions.assertTrue(errors.isEmpty());
	}
	
}
