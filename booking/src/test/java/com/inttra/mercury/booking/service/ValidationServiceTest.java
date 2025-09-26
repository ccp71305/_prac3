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
import com.inttra.mercury.booking.dgs.validation.DGSApiValidations;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Common.Types.WeightType;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.MarksAndNumber;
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
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.inttra.mercury.booking.service.ValidationService.INTTRA_ALIAS_OWNER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.doNothing;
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
        DGSApiValidations dgsApiValidations = mock(DGSApiValidations.class);
        ValidationPlanFactory validationPlanFactory = ValidationPlanFactory.builder()
                .optionalValidations(new OptionalValidations(referenceDataService, Clock.systemUTC()))
                .partyValidations(partyValidations)
                .headerLocationValidations(new HeaderLocationValidations())
                .requestLegValidations(new RequestLegValidations())
                .requestAmendReferenceValidations(new ReferenceValidations())
                .requestAmendLocationValidations(new LocationValidations(validationHelper))
                .bookerValidations(new BookerValidations(bookingLocator))
                .requestAmendEquipmentValidations(new EquipmentValidations(referenceDataService, validationHelper))
                .requestAmendCargoValidations(new CargoValidations(validationHelper, referenceDataService, dgsApiValidations))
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
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType = PackageType.builder().description("Aerosol").edifactCode("AE").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);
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
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType = PackageType.builder().description("Aerosol").edifactCode("AE").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);
        Map<PartyRole, TransactionParty> resolvedParties = context.getResolvedParties();

        TransactionParty actualCarrierParty = resolvedParties.get(PartyRole.Carrier);
        Assert.assertEquals(actualCarrierParty.getContacts(), contract.getSinglePartyOfType(PartyRole.Carrier).get().getContacts());
    }
    
    @Test
    public void testNonCodedPartiesAndContacts() {
        
        TransactionParty booker = buildSinglePartywithContact(PartyRole.Booker, 
            ContactType.InformationContact, ContactType.NotificationContact);
        String bookerCompanyId = booker.getPartyINTTRACompanyId();
    
        TransactionParty carrier = buildSinglePartywithContact(PartyRole.Carrier,
            ContactType.InformationContact, ContactType.NotificationContact);
    
        TransactionParty forwarder = buildSinglePartywithContact(PartyRole.Forwarder,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        // Create a MR as non-coded party 
        TransactionParty messageRecipient = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        messageRecipient.setPartyINTTRACompanyId(null); // non-coded 
        
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setParties(Arrays.asList(booker, carrier, forwarder, messageRecipient));
    
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        
        // stubbing
        when(partyLocator.resolveParty(request.getBooker(), INTTRA_ALIAS_OWNER)).thenCallRealMethod();
        when(partyLocator.resolveInttraCompanyId(PartyRole.Booker, bookerCompanyId )).thenReturn(booker);
        doNothing().when(partyValidations).verifyBooker(booker, booker, BookingState.REQUEST);
        
        when(partyLocator.resolveCarrier(request.getCarrier(), booker.getPartyId())).thenCallRealMethod();
        when(partyLocator.resolveParty(request.getCarrier(), bookerCompanyId )).thenReturn(carrier);
        
        when(partyLocator.resolveParty(any(Party.class), any(String.class), any())).thenCallRealMethod();
        when(partyLocator.resolveParty(request.getParty(PartyRole.Forwarder), bookerCompanyId, null)).thenReturn(forwarder);
        
    
        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, request,null);
        
        assertThat(context).isNotNull();
        assertThat(context.getResolvedParties()).isNotNull().isNotEmpty();
        assertThat(context.getResolvedParties()).hasSize(3); // booker, carrier, forwarder 
        assertThat(context.getResolvedParties().get(PartyRole.Booker)).isNotNull().isEqualTo(booker);
        assertThat(context.getResolvedParties().get(PartyRole.Carrier)).isNotNull().isEqualTo(carrier);
        assertThat(context.getResolvedParties().get(PartyRole.Forwarder)).isNotNull().isEqualTo(forwarder);
        assertThat(context.getNonCodedParties()).isNotNull().isNotEmpty();
        assertThat(context.getNonCodedParties()).hasSize(1);
        assertThat(context.getNonCodedParties().get(PartyRole.MessageRecipient)).isNotNull().isEqualTo(messageRecipient);
    }
    
    @Test
    public void testNonCodedPartiesWithInvalidCompanyId_Request() {    
    
        TransactionParty booker = buildSinglePartywithContact(PartyRole.Booker,
            ContactType.InformationContact, ContactType.NotificationContact);
        String bookerCompanyId = booker.getPartyINTTRACompanyId();
    
        TransactionParty carrier = buildSinglePartywithContact(PartyRole.Carrier,
            ContactType.InformationContact, ContactType.NotificationContact);
    
        TransactionParty forwarder = buildSinglePartywithContact(PartyRole.Forwarder,
            ContactType.InformationContact, ContactType.NotificationContact);
    
        TransactionParty consignee = buildSinglePartywithContact(PartyRole.Consignee,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        // set invalid company id that will not get resolved
        consignee.setPartyINTTRACompanyId("DEM004097");        
    
        // Create a MR as non-coded party 
        TransactionParty messageRecipient = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        messageRecipient.setPartyINTTRACompanyId(null); // non-coded 
        
        BookingRequestContract request = new BookingRequestContract();
        request.setBookingState(BookingState.REQUEST);
        request.setParties(Arrays.asList(booker, carrier, forwarder, consignee, messageRecipient));
    
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
    
        // stubbing
        when(partyLocator.resolveParty(request.getBooker(), INTTRA_ALIAS_OWNER)).thenCallRealMethod();
        when(partyLocator.resolveInttraCompanyId(PartyRole.Booker, bookerCompanyId )).thenReturn(booker);
        doNothing().when(partyValidations).verifyBooker(booker, booker, BookingState.REQUEST);
    
        when(partyLocator.resolveCarrier(request.getCarrier(), booker.getPartyId())).thenCallRealMethod();
        when(partyLocator.resolveParty(request.getCarrier(), bookerCompanyId )).thenReturn(carrier);
    
        when(partyLocator.resolveParty(any(Party.class), any(String.class), any())).thenCallRealMethod();
        
        when(partyLocator.resolveParty(request.getParty(PartyRole.Forwarder), bookerCompanyId, null))
            .thenReturn(forwarder);
        
        when(partyLocator.resolveParty(request.getParty(PartyRole.Consignee), bookerCompanyId, null))
            .thenReturn(TransactionParty.builder().partyRole(PartyRole.Consignee.toString()).build());
        
        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, request,null);
    
        assertThat(context).isNotNull();
        
        assertThat(context.getResolvedParties()).isNotNull().isNotEmpty();
        assertThat(context.getResolvedParties()).hasSize(3); // booker, carrier, forwarder
        assertThat(context.getResolvedParties().get(PartyRole.Booker)).isNotNull().isEqualTo(booker);
        assertThat(context.getResolvedParties().get(PartyRole.Carrier)).isNotNull().isEqualTo(carrier);
        assertThat(context.getResolvedParties().get(PartyRole.Forwarder)).isNotNull().isEqualTo(forwarder);
        
        assertThat(context.getNonCodedParties()).isNotNull().isNotEmpty();
        assertThat(context.getNonCodedParties()).hasSize(2); // consignee with invalid company id, message recipient
        assertThat(context.getNonCodedParties().get(PartyRole.MessageRecipient)).isNotNull().isEqualTo(messageRecipient);
        assertThat(context.getNonCodedParties().get(PartyRole.Consignee)).isNotNull().isEqualTo(consignee);
    }
    
    @Test
    public void testNonCodedPartiesWithInvalidCompanyId_Confirm() {
        
        TransactionParty carrier = buildSinglePartywithContact(PartyRole.Carrier,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        TransactionParty resolvedCarrier = buildSinglePartywithContact(PartyRole.Carrier,
            ContactType.InformationContact, ContactType.NotificationContact);
        resolvedCarrier.setPartyINTTRACompanyId(carrier.getPartyINTTRACompanyId());
        
        TransactionParty forwarder = buildSinglePartywithContact(PartyRole.Forwarder,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        TransactionParty shipper = buildSinglePartywithContact(PartyRole.Shipper,
            ContactType.InformationContact, ContactType.NotificationContact);
        
        // set invalid company id that will not get resolved
        forwarder.setPartyINTTRACompanyId("DEM004097");
        shipper.setPartyINTTRACompanyId("DEM004097");
        
        // Create a MR as non-coded party 
        TransactionParty messageRecipient = buildSinglePartywithContact(PartyRole.MessageRecipient,
            ContactType.InformationContact, ContactType.NotificationContact);
        messageRecipient.setPartyINTTRACompanyId(null); // non-coded 
        
        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setParties(Arrays.asList(carrier, forwarder, shipper, messageRecipient));
        
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        
        
        // stubbing
        when(partyLocator.resolveCarrier(confirm.getCarrier())).thenCallRealMethod();
        when(partyLocator.resolveParty(confirm.getCarrier(), PartyLocator.INTTRA_ID)).thenReturn(resolvedCarrier);
        
        when(partyLocator.resolveParty(any(Party.class), any(String.class), any())).thenCallRealMethod();
        
        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, confirm,null);
        
        assertThat(context).isNotNull();
        
        assertThat(context.getResolvedParties()).isNotNull().isNotEmpty();
        assertThat(context.getResolvedParties()).hasSize(1); // carrier
        assertThat(context.getResolvedParties().get(PartyRole.Carrier)).isNotNull().isNotEqualTo(carrier);
        assertThat(context.getResolvedParties().get(PartyRole.Carrier)).isEqualTo(resolvedCarrier);
        
        assertThat(context.getNonCodedParties()).isNotNull().isNotEmpty();
        assertThat(context.getNonCodedParties()).hasSize(3); // shipper with invalid company id, forwarder with invalid company id, message recipient
        assertThat(context.getNonCodedParties().get(PartyRole.MessageRecipient)).isNotNull().isEqualTo(messageRecipient);
        assertThat(context.getNonCodedParties().get(PartyRole.Shipper)).isNotNull().isEqualTo(shipper);
        assertThat(context.getNonCodedParties().get(PartyRole.Forwarder)).isNotNull().isEqualTo(forwarder);
    }
    
    private TransactionParty buildSinglePartywithContact(PartyRole role, ContactType... contactTypes) {
        TransactionParty party = TestSupport.getTransactionParty(role);
        assertThat(party.getPartyRole()).isEqualTo(role.toString());
        for (ContactType type : contactTypes) {
            party.addContact(buildContactWithPhoneFax(String.join("_", role.name(), type.name()), type));
        }
        return party;
    }
    
    private Contact buildContactWithPhoneFax(String name, ContactType type) {
        return Contact.builder()            
            .contactType(type)
            .emails(Arrays.asList(name+"@e2open.com"))
            .phones(Arrays.asList("111-222-3333"))
            .faxes(Arrays.asList("444-555-6666"))
            .build();
    }
    
    private Contact buildContactWithEmptyStrings(String name, ContactType type) {
        return Contact.builder()
            .contactType(type)
            .emails(Arrays.asList(""))
            .phones(Arrays.asList(""))
            .faxes(Arrays.asList(""))
            .build();
    }

    @Test
    public void testMarksNumber() throws IOException {
        String source = TestSupport.getResourceAsString("marksAndNumberRequest.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType = PackageType.builder().description("Aerosol").edifactCode("AE").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);
        List<MarksAndNumber> actualMarksAndNumbers = contract.getPackageDetails().get(0).getMarksAndNumbers();
        List<String> firstMarks = Arrays.asList(("MA RK1#$%MARK2#$%MA RK3#$%MARK4#$%MARK5#$%MARK6#$%MARK7#$%MARK8" +
                "#$%MARK9#$%MARk10").split(ValidationService.MARKS_AND_NUMBER_TOKEN_REGEX));
        List<String> secondMarks = Arrays.asList(("MARK21#$%MARK22#$%MARK23#$%MARK24#$%MARK25#$%MARK26#$%MARK27" +
                "#$%MARK28#$%MARK29#$%MARK210").split(ValidationService.MARKS_AND_NUMBER_TOKEN_REGEX));

        assertThat(actualMarksAndNumbers).isNotNull();
        assertThat(actualMarksAndNumbers.get(0).getMarks()).isEqualTo(firstMarks);
        assertThat(actualMarksAndNumbers.get(1).getMarks()).isEqualTo(secondMarks);
    }

    @Test
    public void testMarksNumberMultiple() throws IOException {
        String source = TestSupport.getResourceAsString("marksAndNumberRequest_1.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType = PackageType.builder().description("Aerosol").edifactCode("AE").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);
        List<MarksAndNumber> actualMarksAndNumbers = contract.getPackageDetails().get(0).getMarksAndNumbers();
        List<String> firstMarks = Arrays.asList(new String[]{"PACKAGING MARKS 1",
                "PACKAGING MARKS 2",
                "PACKAGING MARKS 3"});
        List<String> secondMarks = Arrays.asList(new String[]{"PACKAGING MARKS 21",
                "PACKAGING MARKS 22",
                "PACKAGING MARKS 23"});

        assertThat(actualMarksAndNumbers).isNotNull();
        assertThat(actualMarksAndNumbers.get(0).getMarks()).isEqualTo(firstMarks);
        assertThat(actualMarksAndNumbers.get(1).getMarks()).isEqualTo(secondMarks);
    }

    @Test
    public void testEnrichBookerContactWithIMOPackage() throws IOException {

        String source = TestSupport.getResourceAsString("request_with_dgs_additional_fields.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType =
                PackageType.builder().description("STEEL DRUMS, NON-REMOVABLE HEAD").imoCode("1A1").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getDangerousPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);
        Map<PartyRole, TransactionParty> resolvedParties = context.getResolvedParties();

        TransactionParty actualBookerParty = resolvedParties.get(PartyRole.Booker);
        assertThat(actualBookerParty).isNotNull().hasFieldOrPropertyWithValue("contacts",
                contract.getParty(PartyRole.Booker).getContacts());

        TransactionParty actualShipperParty = resolvedParties.get(PartyRole.Shipper);
        assertThat(actualShipperParty).isNotNull().hasFieldOrPropertyWithValue("contacts",
                contract.getParty(PartyRole.Shipper).getContacts());

        Set<PackageType> imoPackages = context.getPackageTypeSet();
        assertThat(imoPackages).isNotEmpty();
        assertThat(packageType).isIn(imoPackages);
    }

    @Test
    public void testTNEConversionWithoutIndicator() throws IOException {

        String source = TestSupport.getResourceAsString("request_with_tne_fields.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType =
                PackageType.builder().description("STEEL DRUMS, NON-REMOVABLE HEAD").imoCode("1A1").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getDangerousPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);
     

        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue().equals("5140.00")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue().equals("3140.00")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList() !=null 
                && contract.getPackageDetails().get(0).getSplitGoodsDetailsList().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue().equals("4140.00")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue().equals("3140.00")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue().equals("4140.00")).isTrue();


        assertThat(contract.getEquipments().get(0).getNetWeight()!=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue().equals("6140.00")).isTrue();


    }

    @Test
    public void testTNEConversionWithRoRoIndicator() throws IOException {

        String source = TestSupport.getResourceAsString("request_with_tne_fields.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        contract.setCargoRoRoIndicator(true);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType =
                PackageType.builder().description("STEEL DRUMS, NON-REMOVABLE HEAD").imoCode("1A1").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getDangerousPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);


        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue().equals("5.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue().equals("3.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList() !=null
                && contract.getPackageDetails().get(0).getSplitGoodsDetailsList().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue().equals("4.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue().equals("3.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue().equals("4.14")).isTrue();

        assertThat(contract.getEquipments().get(0).getNetWeight()!=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue().equals("6.14")).isTrue();


    }


    @Test
    public void testTNEConversionWithBBIndicator() throws IOException {

        String source = TestSupport.getResourceAsString("request_with_tne_fields.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        contract.setCargoBreakBulkIndicator(true);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType =
                PackageType.builder().description("STEEL DRUMS, NON-REMOVABLE HEAD").imoCode("1A1").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getDangerousPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);


        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue().equals("5.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue().equals("3.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList() !=null
                && contract.getPackageDetails().get(0).getSplitGoodsDetailsList().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue().equals("4.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue().equals("3.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue().equals("4.14")).isTrue();

        assertThat(contract.getEquipments().get(0).getNetWeight()!=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue().equals("6.14")).isTrue();

    }

    @Test
    public void testTNEConversionWithBothIndicator() throws IOException {

        String source = TestSupport.getResourceAsString("request_with_tne_fields.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        contract.setCargoRoRoIndicator(true);
        contract.setCargoBreakBulkIndicator(true);
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType =
                PackageType.builder().description("STEEL DRUMS, NON-REMOVABLE HEAD").imoCode("1A1").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getDangerousPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);


        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue().equals("5.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue().equals("3.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList() !=null
                && contract.getPackageDetails().get(0).getSplitGoodsDetailsList().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue().equals("4.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue().equals("3.14")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue().equals("4.14")).isTrue();


        assertThat(contract.getEquipments().get(0).getNetWeight()!=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType()== WeightType.TNE).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue().equals("6.14")).isTrue();

    }


    @Test
    public void testInvalidTNEConversionWithoutIndicator() throws IOException {

        String source = TestSupport.getResourceAsString("request_with_tne_fields.json");
        BookingRequestContract contract = JsonSupport.fromJson(source, BookingRequestContract.class);
        contract.getPackageDetails().get(0).getGoodsGrossWeight().setWeightValue("wiwiwi");
        PartyLocator partyLocator = mock(PartyLocator.class);
        PartyValidations partyValidations = mock(PartyValidations.class);
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        BookingLocator bookingLocator = mock(BookingLocator.class);
        ReferenceDataService referenceDataService = mock(ReferenceDataService.class);
        TransactionParty bookerParty =
                TransactionParty.builder().partyRole(PartyRole.Booker.name()).partyINTTRACompanyId(contract.getBookerId()).build();
        TransactionParty carrierParty =
                TransactionParty.builder().partyRole(PartyRole.Carrier.name()).partyINTTRACompanyId(contract.getCarrierId()).build();
        TransactionParty shipper =
                TransactionParty.builder().partyRole(PartyRole.Shipper.name()).partyINTTRACompanyId(contract.getShipperId()).build();
        PackageType packageType =
                PackageType.builder().description("STEEL DRUMS, NON-REMOVABLE HEAD").imoCode("1A1").build();


        doReturn(bookerParty).when(partyLocator).resolveParty(contract.getBooker(), "1000");
        doReturn(carrierParty).when(partyLocator).resolveCarrier(contract.getCarrier(), contract.getBookerId());
        doReturn(shipper).when(partyLocator).resolveParty(any(), any(), any());
        doReturn(Optional.of(packageType)).when(referenceDataService).getDangerousPackageType(any(), any());

        ValidationService validationService = new ValidationService(bookingLocator, locationEnrichment, partyLocator, null, null, partyValidations, referenceDataService, null);
        ValidationContext context = validationService.buildValidationContext(null, contract,null);


        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsNetWeight().getWeightValue().equals("5140.00")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getGoodsGrossWeight().getWeightValue().equals("wiwiwi")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList() !=null
                && contract.getPackageDetails().get(0).getSplitGoodsDetailsList().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getSplitGoodsDetailsList().get(0).getGrossWeight().getWeightValue().equals("4140.00")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getNetNetWeight().getWeightValue().equals("3140.00")).isTrue();


        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails()!=null
                && contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().size()>0).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getPackageDetails().get(0).getDangerousGoods().get(2).getSplitGoodsDetails().get(0).getGrossWeight().getWeightValue().equals("4140.00")).isTrue();


        assertThat(contract.getEquipments().get(0).getNetWeight()!=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightType()== WeightType.KGM).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue() !=null).isTrue();
        assertThat(contract.getEquipments().get(0).getNetWeight().getWeightValue().equals("6140.00")).isTrue();


    }
}
