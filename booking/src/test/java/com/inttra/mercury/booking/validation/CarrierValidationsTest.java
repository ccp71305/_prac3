package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import org.junit.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarrierValidationsTest {

    @Test
    public void matchCarrierOnRecord() {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String swapCarrierId = TestSupport.genRandomString("CARRIER_");
        String swapCarrierName = TestSupport.genRandomString("CARRIER_");

        String newCarrierId = TestSupport.genRandomString("CARRIER_");
        String newCarrierName= TestSupport.genRandomString("CAR_Name");

        ValidationContext validationContext =Mockito.mock(ValidationContext.class);
        TransactionParty newCarrier = new TransactionParty();
        newCarrier.setPartyINTTRACompanyId(newCarrierId);
        Map<PartyRole,TransactionParty> resolvedParties = new HashMap<>();
        resolvedParties.put(PartyRole.Carrier,newCarrier);
        Mockito.when(validationContext.getResolvedParties()).thenReturn(resolvedParties);

        Booking booking = Mockito.mock(Booking.class);
        TransactionParty swapCarrier = new TransactionParty();
        swapCarrier.setPartyINTTRACompanyId(swapCarrierId);
        swapCarrier.setPartyName(swapCarrierName);
        Mockito.when(validationContext.getBooking()).thenReturn(booking);
        Mockito.when(validationContext.getBooking().calcCarrier()).thenReturn(swapCarrier);

        List<BookingDetail> bookingDetails = new ArrayList<>();

        BookingDetail bookingDetail = Mockito.mock(BookingDetail.class);
        bookingDetails.add(bookingDetail);
        Mockito.when(validationContext.getBooking()).thenReturn(booking);
        Mockito.when(validationContext.getBooking().getDetails()).thenReturn(bookingDetails);
       // Mockito.when(validationContext.getBooking().getDetails().get(0)).thenReturn(bookingDetail);
        //Mockito.when(validationContext.getBooking().getDetails().get(0).getCarrierId()).thenReturn(carrierId);

        BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
        Party newCarrier1 = Mockito.mock(Party.class);
        Mockito.when(contract.getCarrier()).thenReturn(newCarrier1);
        Mockito.when(contract.getCarrier().getPartyName()).thenReturn(newCarrierName);

        CarrierValidations carrierValidations = new CarrierValidations();
        List<ValidationError> errors = carrierValidations.matchCarrierOnRecord(contract,validationContext);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_200118);
    }
}