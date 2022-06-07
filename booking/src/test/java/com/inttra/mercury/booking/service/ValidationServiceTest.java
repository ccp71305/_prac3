package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.model.Condition;
import com.inttra.mercury.booking.carrierrule.model.ConditionOperator;
import com.inttra.mercury.booking.carrierrule.model.ModuleType;
import com.inttra.mercury.booking.carrierrule.model.Operator;
import com.inttra.mercury.booking.carrierrule.model.OptionalValidation;
import com.inttra.mercury.booking.carrierrule.model.TargetType;
import com.inttra.mercury.booking.carrierrule.model.ValueType;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.validation.CargoValidations;
import com.inttra.mercury.booking.model.request.validation.EquipmentValidations;
import com.inttra.mercury.booking.model.request.validation.LocationValidations;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.networkservices.referencedata.model.PackageType;
import com.inttra.mercury.booking.validation.BookerValidations;
import com.inttra.mercury.booking.validation.CarrierValidations;
import com.inttra.mercury.booking.validation.HeaderLocationValidations;
import com.inttra.mercury.booking.validation.OptionalValidations;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.ReferenceValidations;
import com.inttra.mercury.booking.validation.RequestLegValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationHelper;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.util.CollectionSupport;
import com.inttra.mercury.util.JsonSupport;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.io.IOException;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ValidationServiceTest {


    @Test
    public void testCalcCarrierRules() {

        Integer carrierId = 888999;
        Integer bookerId = 999999;
        String placeOfReceiptLocationCode = "USLBC";
        String placeOfDeliveryLocationCode = "CNSHA";
        Channel channel = Channel.WEB;
        List<Condition> conditions = CollectionSupport.list(
                new Condition(TargetType.BOOKER, Operator.IN, ValueType.INTTRA_COMPANY_ID, CollectionSupport.list(bookerId.toString())),
                new Condition(TargetType.CHANNEL, Operator.IN, ValueType.CHANNEL, CollectionSupport.list(Channel.WEB.name())));

        OptionalValidation carrierRule = new OptionalValidation(carrierId, ModuleType.Booking, "cargoWeightRequired",
                conditions, ConditionOperator.AND, null, null);

        InttraPrincipal actor = mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(bookerId);

        PartyLocator partyLocator = mock(PartyLocator.class);
        when(partyLocator.resolveParty(any(Party.class), anyString()))
                .thenAnswer((Answer<TransactionParty>) invocation -> invocation.getArgument(0));

        OptionalValidationsService optionalValidationsService = mock(OptionalValidationsService.class);
        when(optionalValidationsService.getOptionalValidations(eq(String.valueOf(carrierId))))
                .thenReturn(CollectionSupport.list(carrierRule));

        NetworkParticipantServiceImpl networkParticipantService = mock(NetworkParticipantServiceImpl.class);

        GeographyService geographyService = mock(GeographyService.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingAuthorizer bookingAuthorizer = mock(BookingAuthorizer.class);
        PartyValidations partyValidations = new PartyValidations();
        ValidationHelper validationHelper = new ValidationHelper();
        ValidationPlanFactory validationPlanFactory = ValidationPlanFactory.builder()
                .optionalValidations(new OptionalValidations(referenceDataService, Clock.systemUTC()))
                .partyValidations(partyValidations)
                .headerLocationValidations(new HeaderLocationValidations())
                .requestLegValidations(new RequestLegValidations())
                .requestAmendReferenceValidations(new ReferenceValidations())
                .requestAmendLocationValidations(new LocationValidations(validationHelper))
                .bookerValidations(new BookerValidations(bookingLocator))
                .requestAmendEquipmentValidations(new EquipmentValidations(referenceDataService, validationHelper))
                .requestAmendCargoValidations(new CargoValidations(validationHelper, referenceDataService))
                .optionalValidationsService(optionalValidationsService)
                .carrierValidations(new CarrierValidations(optionalValidationsService))
                .build();

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, bookingAuthorizer, validationPlanFactory, partyValidations, referenceDataService, networkParticipantService);

        List<String> carrierRules = validationService.calcCarrierRules(actor, String.valueOf(carrierId), String.valueOf(bookerId), placeOfReceiptLocationCode, placeOfDeliveryLocationCode, channel);

        Assert.assertNotNull(carrierRules);
        Assert.assertEquals(carrierRules.size(), 1);
        Assert.assertEquals(carrierRules.get(0), "cargoWeightRequired");

    }

    @Test
    public void testEnrichBookerContact() throws IOException {

        String source = TestSupport.getResourceAsString("request.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.getDescription()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.getDescription()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.getDescription()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType = PackageType.builder().description("Aerosol").edifactCode("AE").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract);
        Map<PartyRole, TransactionParty> resolvedParties = context.getResolvedParties();

        TransactionParty actualBookerParty = resolvedParties.get(PartyRole.Booker);
        Assert.assertEquals(actualBookerParty.getContacts(), contract.getParty(PartyRole.Booker).getContacts());

        TransactionParty actualShipperParty = resolvedParties.get(PartyRole.Shipper);
        Assert.assertEquals(actualShipperParty.getContacts(), contract.getParty(PartyRole.Shipper).getContacts());
    }

    @Test
    public void testEnrichCarrierContact() throws IOException {

        String source = TestSupport.getResourceAsString("confirm.json");
        ConfirmPendingMessage contract = JsonSupport.fromJson(source, ConfirmPendingMessage.class);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.getDescription()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.getDescription()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.getDescription()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType = PackageType.builder().description("Aerosol").edifactCode("AE").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract);
        Map<PartyRole, TransactionParty> resolvedParties = context.getResolvedParties();

        TransactionParty actualCarrierParty = resolvedParties.get(PartyRole.Carrier);
        Assert.assertEquals(actualCarrierParty.getContacts(), contract.getSinglePartyOfType(PartyRole.Carrier).get().getContacts());
    }
}
