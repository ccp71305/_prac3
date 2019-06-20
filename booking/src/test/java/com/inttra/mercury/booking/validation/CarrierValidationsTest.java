package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;

import java.util.Collections;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CarrierValidationsTest {

    private OptionalValidationsService optionalValidationsService;
    private String carrierId;
    private CarrierValidations carrierValidations;
    private ValidationContext validationContext;

    @Before
    public void setUp(){
        optionalValidationsService = Mockito.mock(OptionalValidationsService.class);
        carrierId = TestSupport.genRandomString("CARRIER_");
        carrierValidations = new CarrierValidations(optionalValidationsService);
        validationContext = Mockito.mock(ValidationContext.class);
    }

    @Test
    public void matchCarrierOnRecord() {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String swapCarrierId = TestSupport.genRandomString("CARRIER_");
        String swapCarrierName = TestSupport.genRandomString("CARRIER_");

        String newCarrierId = TestSupport.genRandomString("CARRIER_");
        String newCarrierName = TestSupport.genRandomString("CAR_Name");

        ValidationContext validationContext = Mockito.mock(ValidationContext.class);
        TransactionParty newCarrier = new TransactionParty();
        newCarrier.setPartyINTTRACompanyId(newCarrierId);
        Map<PartyRole, TransactionParty> resolvedParties = new HashMap<>();
        resolvedParties.put(PartyRole.Carrier, newCarrier);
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

        BookingRequestContract contract = Mockito.mock(BookingRequestContract.class);
        Party newCarrier1 = Mockito.mock(Party.class);
        Mockito.when(contract.getCarrier()).thenReturn(newCarrier1);
        Mockito.when(contract.getCarrier().getPartyName()).thenReturn(newCarrierName);

        CarrierValidations carrierValidations = new CarrierValidations(optionalValidationsService);
        List<ValidationError> errors = carrierValidations.matchCarrierOnRecord(contract, validationContext);

        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_200118);
    }

    @Test
    public void doesCarrierAllowSMBN() {
        BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
        BRReference reference = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue(TestSupport.genRandomString("BK_NM_")).build();
        Set<String> carrierRulesList = new HashSet<>();
        carrierRulesList.add(TestSupport.genRandomString("CAR_RULE_"));
        carrierRulesList.add(TestSupport.genRandomString("CAR_RULE_"));
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(carrierId).partyRole(PartyRole.Carrier.toString()).build();

        Mockito.when(requestContract.calcTransactionReferences()).thenReturn(Collections.singletonList(reference));
        Mockito.when(optionalValidationsService.listOptionalValidations(carrierId)).thenReturn(carrierRulesList);
        Mockito.when(validationContext.getCarrier()).thenReturn(carrier);

        // When SMBN provided and Carrier does not allow SMBN
        List<ValidationError> errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_200068);

        // When SMBN provided and Carrier does allow SMBN
        carrierRulesList.add(OptionalValidations.SMBN_RULENAME);
        errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);

        // When SMBN is not provided and Carrier does allow SMBN
        Mockito.when(requestContract.calcTransactionReferences()).thenReturn(Collections.singletonList(reference));
        errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);

    }
}