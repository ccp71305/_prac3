package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.service.BookingLocator;

import java.util.Collections;
import java.util.List;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

public class BookerValidationsTest {
    private static final String ERROR_666660 = "666660";
    @Test
    public void testCarrierReferenceNumberMustMatch() throws Exception {

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);

        BookerValidations validations = new BookerValidations(bookingLocator);

        // neither input nor booking has carrier reference number

        BookingRequestContract bothNullInput = Mockito.mock(BookingRequestContract.class);
        Booking bothNullBooking = Mockito.mock(Booking.class);
        ValidationContext bothNullContext = Mockito.mock(ValidationContext.class);
        Mockito.when(bothNullContext.getBooking()).thenReturn(bothNullBooking);

        List<ValidationError> bothNullErrors =
            validations.carrierReferenceNumberMustMatch(bothNullInput, bothNullContext);

        Assert.assertNotNull(bothNullErrors);
        Assert.assertTrue(bothNullErrors.isEmpty());

        // carrier reference number is the same in both

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
        BookingRequestContract bothIdenticalInput = Mockito.mock(BookingRequestContract.class);
        Mockito.when(bothIdenticalInput.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        Booking bothIdenticalBooking = Mockito.mock(Booking.class);
        Mockito.when(bothIdenticalBooking.getCarrierReferenceNumber())
            .thenReturn(carrierReferenceNumber);
        ValidationContext bothIdenticalContext = Mockito.mock(ValidationContext.class);
        Mockito.when(bothIdenticalContext.getBooking()).thenReturn(bothIdenticalBooking);

        List<ValidationError> bothIdenticalErrors =
            validations.carrierReferenceNumberMustMatch(bothIdenticalInput, bothIdenticalContext);

        Assert.assertNotNull(bothIdenticalErrors);
        Assert.assertTrue(bothIdenticalErrors.isEmpty());

        // carrier reference number differs

        String inputCarrierReferenceNumber = TestSupport.genRandomString("INPUT_CARRIER_REFERENCE_");
        String bookingCarrierReferenceNumber =
            TestSupport.genRandomString("BOOKING_CARRIER_REFERENCE_");
        BookingRequestContract differentInput = Mockito.mock(BookingRequestContract.class);
        Mockito.when(differentInput.getCarrierReferenceNumber())
            .thenReturn(inputCarrierReferenceNumber);
        Booking differentBooking = Mockito.mock(Booking.class);
        Mockito.when(differentBooking.getCarrierReferenceNumber())
            .thenReturn(bookingCarrierReferenceNumber);
        ValidationContext differentContext = Mockito.mock(ValidationContext.class);
        Mockito.when(differentContext.getBooking()).thenReturn(differentBooking);

        List<ValidationError> differentErrors =
            validations.carrierReferenceNumberMustMatch(differentInput, differentContext);

        Assert.assertNotNull(differentErrors);
        Assert.assertEquals(differentErrors.size(), 1);
        Assert.assertEquals(differentErrors.get(0).getCode(), BookerValidations.ERROR_200069);
    }

    @Test
    public void testCarrierReferenceNumberMustBeUnique() throws Exception {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.getCarrierId()).thenReturn(carrierId);
        Mockito.when(booking.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        Mockito.when(booking.calcState()).thenReturn(BookingState.PENDING);

        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
    Mockito.when(
            bookingLocator.findActiveBookingsByCarrierIdAndCarrierReferenceNumber(
                Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber)))
        .thenReturn(Collections.singletonList(booking));

        BookerValidations validations = new BookerValidations(bookingLocator);

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        BRReference brReference = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue(carrierReferenceNumber).build();
        Mockito.when(input.calcTransactionReferences()).thenReturn(Collections.singletonList(brReference));

        ValidationContext context = Mockito.mock(ValidationContext.class);
        Mockito.when(context.getCarrier())
            .thenReturn(SimpleParty.builder()
            		.partyRole(PartyRole.Carrier)
            		.partyId(carrierId)
            		.partyName1(carrierId)
            		.build());

        List<ValidationError> errors = validations.carrierReferenceNumberMustBeUnique(input, context);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), BookerValidations.ERROR_200065);
    }

    @Test
    public void testBookerParty() {
        TransactionParty contractbookerParty1 = TransactionParty.builder().partyINTTRACompanyId("888999")
            .partyRole(PartyRole.Booker.toString()).partyName1("ABC").build();

        String customerVersionBookerPartyID = "888999";

        BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setBookerId(customerVersionBookerPartyID);
        Booking booking = Mockito.mock(Booking.class);
        ValidationContext context = Mockito.mock(ValidationContext.class);
        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);

        Mockito.when(booking.getLatestCustomerBookingDetail()).thenReturn(bookingDetail);
        Mockito.when(context.getBooking()).thenReturn(booking);
        Mockito.when(context.getBooker()).thenReturn(contractbookerParty1);


        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.PENDING);

        BookerValidations bookerValidations = new BookerValidations(bookingLocator);
        List<ValidationError> errorList = bookerValidations.checkForBookerParty(confirmPendingMessage, context);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 0);

    }

    @Test
    public void testBookerParty_Negative() {
        TransactionParty contractbookerParty1 = TransactionParty.builder().partyINTTRACompanyId("888999")
            .partyRole(PartyRole.Booker.toString()).partyName1("ABC").build();

        String customerVersionBookerPartyID = "999999";

        BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setBookerId(customerVersionBookerPartyID);
        Booking booking = Mockito.mock(Booking.class);
        ValidationContext context = Mockito.mock(ValidationContext.class);
        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);

        Mockito.when(booking.getLatestCustomerBookingDetail()).thenReturn(bookingDetail);
        Mockito.when(context.getBooking()).thenReturn(booking);
        Mockito.when(context.getBooker()).thenReturn(contractbookerParty1);


        ConfirmPendingMessage confirmPendingMessage = new ConfirmPendingMessage();
        confirmPendingMessage.setBookingState(BookingState.PENDING);

        BookerValidations bookerValidations = new BookerValidations(bookingLocator);
        List<ValidationError> errorList = bookerValidations.checkForBookerParty(confirmPendingMessage, context);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 1);
        Assert.assertEquals(errorList.get(0).getKey(), "206809");

    }
    
    @Test
    public void testBookerParty_Amend(){
        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);    
        BookerValidations validations = new BookerValidations(bookingLocator);
        
        // no errors when booker party matches 
        TransactionParty bookerParty = TransactionParty.builder().partyINTTRACompanyId("808242")
            .partyRole(PartyRole.Booker.toString()).partyName1("John Galt").build();
    
        String customerVersionBookerPartyID = "808242";
    
        BookingDetail bookingDetail = new BookingDetail();
        bookingDetail.setBookerId(customerVersionBookerPartyID);        
        
        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.getLatestCustomerBookingDetail()).thenReturn(bookingDetail);
        
        ValidationContext context = Mockito.mock(ValidationContext.class);    
        Mockito.when(context.getBooking()).thenReturn(booking);
        Mockito.when(context.getBooker()).thenReturn(bookerParty);
        
        BookingRequestContract amendMessage = new BookingRequestContract();
        amendMessage.setBookingState(BookingState.AMEND);
    
        List<ValidationError> errorList = validations.checkForBookerParty(amendMessage, context);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 0);
        
        // Validation error when booker party changes after submission
        bookerParty.setPartyINTTRACompanyId("999999");
        errorList = validations.checkForBookerParty(amendMessage, context);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 1);
        Assert.assertEquals(errorList.get(0).getKey(), "206809");
    }
    
    @Test
    public void testRejectAmendIfNonInttra() {

    	Booking booking = Mockito.mock(Booking.class);
    	Mockito.when(booking.isNonInttraBooking()).thenReturn(true);
    	
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	Mockito.when(context.getBooking()).thenReturn(booking);
    	
    	BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);

    	BookingRequestContract amend = new BookingRequestContract();
    	amend.setBookingState(BookingState.AMEND);

        BookerValidations bookerValidations = new BookerValidations(bookingLocator);
        List<ValidationError> errorList = bookerValidations.rejectIfNonInttra(amend, context);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 1);
        Assert.assertEquals(errorList.get(0).getKey(), BookerValidations.ERROR_000200);

    }
    
    @Test
    public void testRejectCancelIfNonInttra() {

    	Booking booking = Mockito.mock(Booking.class);
    	Mockito.when(booking.isNonInttraBooking()).thenReturn(true);
    	
    	ValidationContext context = Mockito.mock(ValidationContext.class);
    	Mockito.when(context.getBooking()).thenReturn(booking);
    	
    	BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);

    	CancelMessage cancel = new CancelMessage();

        BookerValidations bookerValidations = new BookerValidations(bookingLocator);
        List<ValidationError> errorList = bookerValidations.rejectIfNonInttra(cancel, context);
        Assert.assertNotNull(errorList);
        Assert.assertEquals(errorList.size(), 1);
        Assert.assertEquals(errorList.get(0).getKey(), BookerValidations.ERROR_000200);
    }


    @Test
    public void testCheckShipmentIdExists_NoErrors() {
        // Mock dependencies
        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        BookerValidations validations = new BookerValidations(bookingLocator);

        Contract contract = Mockito.mock(Contract.class);
        ValidationContext context = Mockito.mock(ValidationContext.class);

        // Set up contract with EDI channel and valid shipment ID
        Mockito.when(contract.getChannel()).thenReturn(Channel.EDI);
        Mockito.when(contract.getShipmentId()).thenReturn("VALID_SHIPMENT_ID");

        // Call the method
        List<ValidationError> errors = validations.checkShipmentIdExists(contract, context);

        // Assert no errors
        Assert.assertNotNull(errors);
        Assert.assertTrue(errors.isEmpty());
    }

    @Test
    public void testCheckShipmentIdExists_MissingShipmentId() {
        // Mock dependencies
        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        BookerValidations validations = new BookerValidations(bookingLocator);

        Contract contract = Mockito.mock(Contract.class);
        ValidationContext context = Mockito.mock(ValidationContext.class);

        // Set up contract with EDI channel and missing shipment ID
        Mockito.when(contract.getChannel()).thenReturn(Channel.EDI);
        Mockito.when(contract.getShipmentId()).thenReturn(null);

        // Call the method
        List<ValidationError> errors = validations.checkShipmentIdExists(contract, context);

        // Assert one error
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), BookerValidationsTest.ERROR_666660);
        Assert.assertEquals(errors.get(0).getInvalidFieldName(), BookerValidations.SHIPMENT_ID);
    }

    @Test
    public void testCheckShipmentIdExists_NonEDIChannel() {
        // Mock dependencies
        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        BookerValidations validations = new BookerValidations(bookingLocator);

        Contract contract = Mockito.mock(Contract.class);
        ValidationContext context = Mockito.mock(ValidationContext.class);

        // Set up contract with non-EDI channel
        Mockito.when(contract.getChannel()).thenReturn(Channel.API);

        // Call the method
        List<ValidationError> errors = validations.checkShipmentIdExists(contract, context);

        // Assert no errors
        Assert.assertNotNull(errors);
        Assert.assertTrue(errors.isEmpty());
    }
}
