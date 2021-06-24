package com.inttra.mercury.booking.validation;

import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
    public void doesCarrierAllowSMBN_BookerMatches() {
        BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
        BRReference bookingNumber = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue(TestSupport.genRandomString("BK_NM_")).build();

        OptionalValidation smbnRule1 = OptionalValidation.builder()
                .ruleName(OptionalValidations.SMBN_RULENAME)
                .conditionOperator(ConditionOperator.AND)
                .conditions(Collections.singletonList(Condition.builder()
                        .operator(Operator.EQ)
                        .targetType(TargetType.BOOKER)
                        .valueType(ValueType.INTTRA_COMPANY_ID)
                        .values(Collections.singletonList("666666"))
                        .build()))
                .build();

        OptionalValidation smbnRule2 = OptionalValidation.builder()
                .ruleName(OptionalValidations.SMBN_RULENAME)
                .conditionOperator(ConditionOperator.AND)
                .conditions(Collections.singletonList(Condition.builder()
                        .operator(Operator.EQ)
                        .targetType(TargetType.BOOKER)
                        .valueType(ValueType.INTTRA_COMPANY_ID)
                        .values(Collections.singletonList("666667"))
                        .build()))
                .build();

        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.toString()).build();

        Mockito.when(requestContract.calcTransactionReferences()).thenReturn(Collections.singletonList(bookingNumber));
        Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Arrays.asList(smbnRule1, smbnRule2));
        Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
        Mockito.when(validationContext.getBooker()).thenReturn(booker);
        Mockito.when(validationContext.isActivated(smbnRule1.getConditions(), ConditionOperator.AND)).thenReturn(true);
        Mockito.when(validationContext.isActivated(smbnRule2.getConditions(), ConditionOperator.AND)).thenReturn(false);

        List<ValidationError> errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 0);
    }

    @Test
    public void doesCarrierAllowSMBN_BookerDoesNotMatches() {
        BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
        BRReference bookingNumber = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue(TestSupport.genRandomString("BK_NM_")).build();

        OptionalValidation smbnRule1 = OptionalValidation.builder()
                .ruleName(OptionalValidations.SMBN_RULENAME)
                .conditionOperator(ConditionOperator.AND)
                .conditions(Collections.singletonList(Condition.builder()
                        .operator(Operator.EQ)
                        .targetType(TargetType.BOOKER)
                        .valueType(ValueType.INTTRA_COMPANY_ID)
                        .values(Collections.singletonList("666668"))
                        .build()))
                .build();

        OptionalValidation smbnRule2 = OptionalValidation.builder()
                .ruleName(OptionalValidations.SMBN_RULENAME)
                .conditionOperator(ConditionOperator.AND)
                .conditions(Collections.singletonList(Condition.builder()
                        .operator(Operator.EQ)
                        .targetType(TargetType.BOOKER)
                        .valueType(ValueType.INTTRA_COMPANY_ID)
                        .values(Collections.singletonList("666667"))
                        .build()))
                .build();

        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();
        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId("666666").partyRole(PartyRole.Booker.toString()).build();

        Mockito.when(requestContract.calcTransactionReferences()).thenReturn(Collections.singletonList(bookingNumber));
        Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Arrays.asList(smbnRule1, smbnRule2));
        Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
        Mockito.when(validationContext.getBooker()).thenReturn(booker);
        Mockito.when(validationContext.isActivated(smbnRule1.getConditions(), ConditionOperator.AND)).thenReturn(false);
        Mockito.when(validationContext.isActivated(smbnRule2.getConditions(), ConditionOperator.AND)).thenReturn(false);

        List<ValidationError> errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_200068);
    }

    //NO SMBN configuration
    @Test
    public void doesCarrierAllowSMBN_NoRule() {
        BookingRequestContract requestContract = Mockito.mock(BookingRequestContract.class);
        BRReference bookingNumber = BRReference.builder().referenceType(BRReferenceType.BookingNumber).referenceValue(TestSupport.genRandomString("BK_NM_")).build();
        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId("888999").partyRole(PartyRole.Carrier.toString()).build();

        Mockito.when(requestContract.calcTransactionReferences()).thenReturn(Collections.singletonList(bookingNumber));
        Mockito.when(optionalValidationsService.getOptionalValidations(carrier.getPartyINTTRACompanyId())).thenReturn(Collections.emptyList());
        Mockito.when(validationContext.getCarrier()).thenReturn(carrier);
        
        List<ValidationError> errors = carrierValidations.doesCarrierAllowSMBN(requestContract, validationContext);
        Assert.assertNotNull(errors);
        Assert.assertEquals(errors.size(), 1);
        Assert.assertEquals(errors.get(0).getCode(), CarrierValidations.ERROR_200068);
    }
}
