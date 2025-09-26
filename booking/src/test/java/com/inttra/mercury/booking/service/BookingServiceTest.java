package com.inttra.mercury.booking.service;

import com.amazonaws.services.dynamodbv2.model.AmazonDynamoDBException;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.google.common.collect.Lists;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.carrierrule.service.OptionalValidationsService;
import com.inttra.mercury.booking.carrierspotrates.service.CarrierSpotRatesService;
import com.inttra.mercury.booking.common.event.EventLogger;
import com.inttra.mercury.booking.common.s3.S3WorkspaceService;
import com.inttra.mercury.booking.config.AppianWayConfig;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.dynamodb.ContractTypeConverter;
import com.inttra.mercury.booking.dynamodb.OffsetDateTimeTypeConverter;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.inbound.MigrationLogic;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.confirmation.artifacts.BCReference;
import com.inttra.mercury.booking.inbound.confirmation.types.BCReferenceType;
import com.inttra.mercury.booking.inbound.confirmation.validation.CargoValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.EquipmentValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.HeaderValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.LegValidations;
import com.inttra.mercury.booking.inbound.decline.DeclineReplaceMessage;
import com.inttra.mercury.booking.inbound.decline.validation.CommentValidations;
import com.inttra.mercury.booking.lambda.S3ArchiveHandler;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.Address;
import com.inttra.mercury.booking.model.Common.Artifacts.Contact;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Common.Artifacts.ValueAddedServiceOffer;
import com.inttra.mercury.booking.model.Common.Types.ContactType;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.ContractEnum;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.request.artifacts.BRReference;
import com.inttra.mercury.booking.model.request.types.BRReferenceType;
import com.inttra.mercury.booking.model.request.validation.LocationValidations;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.booking.networkservices.referencedata.ReferenceDataService;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.booking.outbound.services.OutboundServiceImpl;
import com.inttra.mercury.booking.rapidreservation.model.RapidReservation;
import com.inttra.mercury.booking.rapidreservation.service.RapidReservationService;
import com.inttra.mercury.booking.util.IdGenerator;
import com.inttra.mercury.booking.util.MetaData;
import com.inttra.mercury.booking.util.TaskIdGenerator;
import com.inttra.mercury.booking.validation.BookerValidations;
import com.inttra.mercury.booking.validation.BookingReinstatementValidations;
import com.inttra.mercury.booking.validation.CarrierValidations;
import com.inttra.mercury.booking.validation.DimensionValidations;
import com.inttra.mercury.booking.validation.InttraValidations;
import com.inttra.mercury.booking.validation.MoveTypeValidations;
import com.inttra.mercury.booking.validation.OptionalValidations;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.RequestAmendDocumentValidations;
import com.inttra.mercury.booking.validation.RequestLegValidations;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.dynamo.respository.id.DynamoHashAndSortKey;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Requestor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doCallRealMethod;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

public class BookingServiceTest {

    public static final String INTTRA_ALIAS_OWNER = "1000";

    @Mock
    private TaskIdGenerator taskIdGenerator;

    @Mock
    private BookingConfig inttraRefConfig;

    @Mock
    private BookingDetailDao bookingDetailDao;

    @Mock
    private PartyLocator partyLocator;

    @Mock
    private BookingLocator bookingLocator;

    @Mock
    private BookingEventRelay bookingEventRelay;

    @Mock
    private BookingAuthorizer bookingAuthorizer;

    @Mock
    private LocationEnrichment locationEnrichment;

    @Mock
    private CarrierValidations carrierValidations;

    @Mock
    private InttraValidations inttraValidations;

    @Mock
    private MoveTypeValidations moveTypeValidations;

    @Mock
    private BookerValidations bookerValidations;

    @Mock
    private com.inttra.mercury.booking.validation.PartyValidations partyValidations;

    @Mock
    private com.inttra.mercury.booking.validation.HeaderLocationValidations headerLocationValidations;

    @Mock
    private com.inttra.mercury.booking.inbound.confirmation.validation.HeaderLocationValidations confirmPendingHeaderLocationValidations;

    @Mock
    private com.inttra.mercury.booking.inbound.confirmation.validation.PartyValidations confirmPendingPartyValidations;

    @Mock
    private OptionalValidations optionalValidations;

    @Mock
    private OptionalValidationsService optionalValidationsService;

    @Mock
    private RequestLegValidations requestLegValidations;

    @Mock
    private com.inttra.mercury.booking.inbound.confirmation.validation.ReferenceValidations confirmPendingReferenceValidations;

    @Mock
    private com.inttra.mercury.booking.validation.ReferenceValidations requestAmendReferenceValidations;

    @Mock
    private LegValidations confirmPendingLegValidations;

    @Mock
    private CommentValidations declineCommentValidations;

    @Mock
    private HeaderValidations confirmPendingHeaderValidations;

    @Mock
    private com.inttra.mercury.booking.inbound.decline.validation.HeaderValidations declineHeaderValidations;

    @Mock
    private com.inttra.mercury.booking.model.request.validation.EquipmentValidations requestAmendEquipmentValidations;

    @Mock
    private RequestAmendDocumentValidations requestAmendDocumentValidations;

    private ValidationPlanFactory validationPlanFactory;

    private ValidationService validationService;

    private BookingService bookingService;

    @Mock
    private OutboundServiceImpl outboundService;

    @Mock
    private IdGenerator idGenerator;

    @Mock
    private EquipmentValidations equipmentValidations;

    @Mock
    private CargoValidations cargoValidations;

    @Mock
    private com.inttra.mercury.booking.model.request.validation.CargoValidations requestAmendCargoValidations;

    @Mock
    private LocationValidations requestAmendLocationValidations;

    @Mock
    private S3ArchiveHandler s3ArchiveHandler;

    @Mock
    private RapidReservationService rapidReservationService;

    @Mock
    private MigrationLogic migrationLogic;

    @Mock
    private ReferenceDataService referenceDataService;

    @Mock
    private CarrierSpotRatesService carrierSpotRatesService;

    @Mock
    private NetworkParticipantService networkParticipantService;

    @Mock
    private DimensionValidations dimensionValidations;
    @Mock
    BookingConfig config;
    @Mock
    S3WorkspaceService s3WorkspaceService;
    @Mock
    AppianWayConfig appianWayConfig;

    BookingReinstatementService bookingReinstatementService;

    BookingReinstatementValidations bookingReinstatementValidations;

    ObjectMapper mapper;

    @BeforeMethod
    public void setup() {
        MockitoAnnotations.initMocks(this);
        partyValidations = mock(PartyValidations.class);
        validationPlanFactory = new ValidationPlanFactory(carrierValidations, bookerValidations, inttraValidations,
                partyValidations, headerLocationValidations, confirmPendingHeaderLocationValidations,
                confirmPendingPartyValidations, optionalValidations, optionalValidationsService, requestLegValidations,
                confirmPendingReferenceValidations, requestAmendReferenceValidations, confirmPendingLegValidations, declineCommentValidations,
                equipmentValidations, cargoValidations,confirmPendingHeaderValidations,declineHeaderValidations,
                requestAmendEquipmentValidations, requestAmendCargoValidations, requestAmendLocationValidations,
                dimensionValidations, moveTypeValidations, requestAmendDocumentValidations);
        validationService = Mockito.spy(new ValidationService(bookingLocator, locationEnrichment,
                partyLocator, bookingAuthorizer, validationPlanFactory, partyValidations, referenceDataService, networkParticipantService));
        idGenerator = new IdGenerator(taskIdGenerator, inttraRefConfig, null);
        EventLogger eventLogger = mock(EventLogger.class);
        bookingReinstatementValidations = Mockito.spy(new BookingReinstatementValidations(bookingLocator));
        bookingReinstatementService = Mockito.spy(new BookingReinstatementService(bookingReinstatementValidations));
        when(migrationLogic.isParticipantMigrated(Mockito.any(), Mockito.any())).thenReturn(true);
        bookingService = new BookingService(bookingDetailDao,
                bookingLocator,
                bookingEventRelay,
                validationService,
                outboundService,
                idGenerator,
                eventLogger,
                s3ArchiveHandler,
                rapidReservationService,
                migrationLogic,
                carrierSpotRatesService,
                networkParticipantService,
                config,
                s3WorkspaceService,
                appianWayConfig,bookingReinstatementService);
    }

    @Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "Booking State is Invalid/Missing.")
    public void testHandleNoAction_Request() throws Exception {

        InttraPrincipal actor = mock(InttraPrincipal.class);
        BookingRequestContract input = new BookingRequestContract();
        input.setChannel(Channel.WEB);
        bookingService.request(actor, input, null);
    }

    @Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "Booking State is Invalid/Missing.")
    public void testHandleNoAction_Confirm() throws Exception {

        InttraPrincipal actor = mock(InttraPrincipal.class);
        ConfirmPendingMessage input = new ConfirmPendingMessage();
        input.setChannel(Channel.WEB);
        bookingService.confirm(actor, input, null);
    }

    @Test
    public void testCreateFromConfirm() throws Exception {
        testCreate(Carrier, BookingState.CONFIRM);
    }

    @Test
    public void testCreateFromRequest() throws Exception {
        testCreate(PartyRole.Carrier_CounterParty, BookingState.REQUEST);
    }

    @Test(expectedExceptions = Exception.class)
    public void testCreateFromRequestNoChannel() throws Exception {

        User actor = mock(User.class);
        BookingRequestContract request = (BookingRequestContract) getContract(BookingState.REQUEST, new SimpleParty(), new SimpleParty(), new SimpleParty(), null);

        when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(new SimpleParty());

        bookingService.request(actor, request, null);
    }

    void testCreate(PartyRole role, BookingState expectedState) throws Exception {

        User actor = mock(User.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId =
                expectedState.isCarrierStatus() ? carrierId : TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();

        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyINTTRACompanyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyINTTRACompanyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyINTTRACompanyId(requestorId.toString())
                .partyName1("Requestor")
                .build();
        Contract input = getContract(expectedState, booker, carrier, requestor, null);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(),carrierId)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER, null)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(),carrierId, null)).thenReturn(booker);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        when(bookingDetailDao.save(Mockito.any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {

                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });
        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), any(), any())).thenReturn(CollectionSupport.list(tranLocation1));

        input.setChannel(Channel.WEB);
        ValidationContext context = validationService.buildValidationContext(actor, input,null);

        BookingResult res = bookingService.create(
                input,
                null,
                null,
                context,
                expectedState == BookingState.REQUEST ? BookingState.REQUEST : BookingState.CONFIRM);

        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
        Assert.assertNotNull(res.getBooking());
        Assert.assertNotNull(res.getBooking().getBookingId());
        Assert.assertEquals(res.getBooking().getCarrierId(), carrierId);
        Assert.assertEquals(res.getBooking().getBookerId(), bookerId);
        Assert.assertEquals(res.getBooking().calcState(), expectedState);
        Assert.assertNotNull(res.getBooking().getExpiresOn());
        Assert.assertNotNull(res.getBooking().getChannel());
        Assert.assertEquals(res.getBooking().getChannel(), Channel.WEB);
        if (expectedState == BookingState.REQUEST) {
            Assert.assertFalse(res.getBooking().isNonInttraBooking());
        }
        else if (expectedState == BookingState.CONFIRM) {
            Assert.assertTrue(res.getBooking().isNonInttraBooking());
        }

        List<BookingDetail> details = res.getBooking().getDetails();

        Assert.assertNotNull(details);
        Assert.assertEquals(details.size(), 1);
        Assert.assertEquals(
                details.get(0).getBookingId(), res.getBooking().getBookingId());
        Assert.assertTrue(details.get(0).getSequenceNumber().endsWith(res.getBooking().getInttraReferenceNumber()));
        Assert.assertEquals(details.get(0).getPayload(), input);
        Assert.assertEquals(details.get(0).getVersion(), 1);
        Assert.assertNotNull(details.get(0).getAudit());
        Assert.assertNotNull(details.get(0).getExpiresOn());
        Assert.assertEquals(details.get(0).getExpiresOn(), res.getBooking().getExpiresOn());

        if(expectedState.isCarrierStatus()){
            Mockito.verify(bookingLocator).getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input));
        } else {
            Mockito.verify(bookingLocator).getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input));
        }
        Mockito.verify(bookingDetailDao).save(Mockito.eq(details.get(0)));
        Mockito.verify(bookingEventRelay).bookingWasCreated(Mockito.eq(res.getBooking()), Mockito.eq(context));
        Mockito.verifyNoMoreInteractions(bookingLocator, bookingDetailDao, bookingEventRelay);
    }

    void testIsIgnored(BookingState currentState, BookingState state) throws Exception {

        InttraPrincipal actor = mock(InttraPrincipal.class);
        Contract input;

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = state.isCarrierStatus() ? null : TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");


        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyName1("Requestor")
                .build();

        input = getContract(state, booker, carrier, requestor, inttraReferenceNumber);

        String bookingId = TestSupport.genRandomString("BOOKINGID");
        Date expiresOn = BookingService.calcExpiresOn(OffsetDateTime.now());
        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, input, expiresOn);
        detail.setState(currentState);
        detail.setChannel(Channel.WEB);
        detail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(Lists.newArrayList(booker, carrier))
                .build());

        Booking booking = new Booking(detail);

        when(bookingLocator
                .getBooking(Mockito.any(), Mockito.any(), Mockito.eq(input)))
                .thenReturn(booking);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);

        when(bookingLocator.findByInttraReferenceNumber(eq(inttraReferenceNumber))).thenReturn(booking);


        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), eq(carrierId), eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));
        //PartyEnrichment partyEnrichment = Mockito.mock(PartyEnrichment.class);

        input.setChannel(Channel.WEB);
        BookingResult res = null;
        switch (state) {
            case PENDING:
                res = bookingService.pending(actor,(ConfirmPendingMessage)input, null);
                break;
            case DECLINE:
                //remove booker for decline test case since in Production, booker Party is not supplied by Carrier for Declines
                //having the booker results in code working fine for tests, but resulting in NPE in Prod
                booking.getDetails().get(0).getEnrichedAttributes().getTransactionPartyList().remove(0);
                input.getTransactionParties().remove(0);
                res = bookingService.decline(actor,(DeclineReplaceMessage)input, null);
                break;
            case REPLACE:
                res = bookingService.replace(actor,(DeclineReplaceMessage)input, null);
                break;
            case CANCEL:
                res = bookingService.cancel(actor,(CancelMessage) input, null);
                break;
            case CONFIRM:
                res = bookingService.confirm(actor, (ConfirmPendingMessage)input, null);
                break;
        }

        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(), BookingDisposition.IGNORED);

        Mockito.verifyNoMoreInteractions(outboundService);
    }

    @Test
    public void testConfirmFromRequested() throws Exception {
        testUpdate(BookingState.REQUEST, BookingState.CONFIRM);
    }

    @Test
    public void testConfirmFromAmended() throws Exception {
        testUpdate(BookingState.AMEND, BookingState.CONFIRM);
    }

    @Test
    public void testConfirmFromPending() throws Exception {
        testUpdate(BookingState.PENDING, BookingState.CONFIRM);
    }

    @Test
    public void testConfirmFromConfirmed() throws Exception {
        testUpdate(BookingState.CONFIRM, BookingState.CONFIRM);
    }

    @Test
    public void testAcknowledgeFromRequested() throws Exception {
        testUpdate(BookingState.REQUEST, BookingState.PENDING);
    }

    @Test
    public void testAcknowledgeFromAmended() throws Exception {
        testUpdate(BookingState.AMEND, BookingState.PENDING);
    }

    @Test
    public void testAcknowledgeFromPending() throws Exception {
        testUpdate(BookingState.PENDING, BookingState.PENDING);
    }

    @Test
    public void testDeclineFromRequested() throws Exception {
        testUpdate(BookingState.REQUEST, BookingState.DECLINE);
    }

    @Test
    public void testDeclineFromAmended() throws Exception {
        testUpdate(BookingState.AMEND, BookingState.DECLINE);
    }

    @Test
    public void testDeclineFromCancelledIsIgnored() throws Exception {
        testIsIgnored(BookingState.CANCEL, BookingState.DECLINE);
    }

    @Test
    public void testDeclineFromDeclineIsIgnored() throws Exception {
        testIsIgnored(BookingState.DECLINE, BookingState.DECLINE);
    }

    @Test
    public void testDeclineFromConfirmed() throws Exception {
        testUpdate(BookingState.CONFIRM, BookingState.DECLINE);
    }

    @Test
    public void testReplaceFromRequested() throws Exception {
        testUpdate(BookingState.REQUEST, BookingState.REPLACE);
    }

    @Test
    public void testReplaceFromAmended() throws Exception {
        testUpdate(BookingState.AMEND, BookingState.REPLACE);
    }

    @Test
    public void testReplaceFromPending() throws Exception {
        testUpdate(BookingState.PENDING, BookingState.REPLACE);
    }

    @Test
    public void testReplaceFromConfirmed() throws Exception {
        testUpdate(BookingState.CONFIRM, BookingState.REPLACE);
    }

    @Test
    public void testAmendFromPending() throws Exception {
        testUpdate(BookingState.PENDING, BookingState.AMEND);
    }

    @Test
    public void testAmendFromConfirmed() throws Exception {
        testUpdate(BookingState.CONFIRM, BookingState.AMEND);
    }

    @Test
    public void testCancelFromRequested() throws Exception {
        testUpdate(BookingState.REQUEST, BookingState.CANCEL);
    }

    @Test
    public void testCancelFromAmended() throws Exception {
        testUpdate(BookingState.AMEND, BookingState.CANCEL);
    }

    @Test
    public void testCancelFromCancelledIsIgnored() throws Exception {
        testIsIgnored(BookingState.CANCEL, BookingState.CANCEL);
    }

    @Test
    public void testCancelFromPending() throws Exception {
        testUpdate(BookingState.PENDING, BookingState.CANCEL);
    }

    @Test
    public void testCancelFromConfirmed() throws Exception {
        testUpdate(BookingState.CONFIRM, BookingState.CANCEL);
    }

    @Test
    public void testCancelFromDeclinedIsIgnored() throws Exception {
        testIsIgnored(BookingState.DECLINE, BookingState.CANCEL);
    }

    @Test
    public void testIdGenerator() {
        int loopTimes = 255;
        Set<String> set = new HashSet<>();
        for(int i = 0; i < loopTimes; i++) {
            set.add(idGenerator.getUniqueId("888999"));
        }
        Assert.assertTrue(set.size() == loopTimes);
    }

    @Test
    public void testRapidReservationAssignment() {
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(LocationAdditionalInfo.builder().build());

        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(TestSupport.genRandomString("ID_"))
                .partyRole(PartyRole.Booker.toString()).partyName1(TestSupport.genRandomString("PN_"))
                .build();

        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(TestSupport.genRandomString("ID_"))
                .partyRole(PartyRole.Carrier.toString()).partyName1(TestSupport.genRandomString("PN_"))
                .build();

        enrichedAttributes.addTransactionParty(booker);
        enrichedAttributes.addTransactionParty(carrier);

        String expectedRRCarrierReferenceNumber = TestSupport.genRandomString("RR_CARRIER_REFERENCE");
        when(rapidReservationService.getEligibleRapidReservationSeries(Mockito.any(EnrichedAttributes.class))).thenReturn(Optional.of(RapidReservation.builder().build()));
        when(rapidReservationService.getRapidReservationNumber(Mockito.any(RapidReservation.class))).thenReturn(expectedRRCarrierReferenceNumber);
        BookingRequestContract inputContract = new BookingRequestContract();
        inputContract = bookingService.assignRapidReservedCarrierBookingNumber(inputContract, enrichedAttributes,null);

        Assert.assertNotNull(inputContract);
        Assert.assertNotNull(inputContract.getReferences());
        Assert.assertEquals(inputContract.getReferences().size(), 1);
        Assert.assertEquals(inputContract.getReferences().get(0).getReferenceType(), BRReferenceType.BookingNumber);
        Assert.assertEquals(inputContract.getReferences().get(0).getReferenceValue(), expectedRRCarrierReferenceNumber);
        Assert.assertEquals(inputContract.getCarrierReferenceNumber(), expectedRRCarrierReferenceNumber);
    }

    @Test
    public void testRapidReservationAssignmentForCompanyWithoutRR() {
        EnrichedAttributes enrichedAttributes = new EnrichedAttributes();
        enrichedAttributes.addTransactionLocationInfo(LocationAdditionalInfo.builder().build());

        TransactionParty booker = TransactionParty.builder().partyINTTRACompanyId(TestSupport.genRandomString("ID_"))
                .partyRole(PartyRole.Booker.toString()).partyName1(TestSupport.genRandomString("PN_"))
                .build();

        TransactionParty carrier = TransactionParty.builder().partyINTTRACompanyId(TestSupport.genRandomString("ID_"))
                .partyRole(PartyRole.Carrier.toString()).partyName1(TestSupport.genRandomString("PN_"))
                .build();

        enrichedAttributes.addTransactionParty(booker);
        enrichedAttributes.addTransactionParty(carrier);

        when(rapidReservationService.getEligibleRapidReservationSeries(eq(enrichedAttributes))).thenReturn(Optional.empty());
        BookingRequestContract inputContract = new BookingRequestContract();
        inputContract = bookingService.assignRapidReservedCarrierBookingNumber(inputContract, enrichedAttributes,null);

        Assert.assertNotNull(inputContract);
        Assert.assertNotNull(inputContract.getReferences());
        Assert.assertEquals(inputContract.getReferences().size(), 0);
        verify(rapidReservationService, times(1)).getEligibleRapidReservationSeries(any());
        verifyNoMoreInteractions(rapidReservationService);
    }

    void testUpdate(BookingState currentState, BookingState expectedState) throws Exception {

        Contract input;
        OffsetDateTime now = OffsetDateTime.now();

        InttraPrincipal actor = mock(InttraPrincipal.class);


        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();
        Date expiresOn = BookingService.calcExpiresOn(now);
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");


        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyName1("Requestor")
                .build();

        input = getContract(expectedState, booker, carrier, requestor, inttraReferenceNumber);

        when(actor.getCompanyId()).thenReturn(requestorId);

        when(bookingDetailDao.save(any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {
                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });
        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        /*Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.mock(Party.class),bookerId))
                .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));*/
        SimpleParty bookerParty = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1(bookerId)
                .build();
        when(partyLocator.resolveParty(Mockito.any(Party.class),Mockito.eq(INTTRA_ALIAS_OWNER)))
                .thenReturn(bookerParty);

        Contract prior = getContract(currentState, bookerParty, carrier, requestor, inttraReferenceNumber);
        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, prior, expiresOn);
        detail.setState(currentState);
        detail.setChannel(Channel.WEB);
        detail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(detail.getPayload().getTransactionParties())
                .build());
        Booking booking = new Booking(detail);

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
                .thenReturn(booking);
        when(bookingLocator.findByInttraReferenceNumber(eq(inttraReferenceNumber))).thenReturn(booking);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);


        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);


        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), eq(carrierId), eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input)))
                .thenReturn(booking);

        BookingResult res = null;
        input.setChannel(Channel.WEB);
        switch (expectedState) {
            case CONFIRM:
                res = bookingService.confirm(actor,(ConfirmPendingMessage) input, null);
                break;
            case PENDING:
                res = bookingService.pending(actor,(ConfirmPendingMessage) input, null);
                break;
            case DECLINE:
                res = bookingService.decline(actor,(DeclineReplaceMessage) input, null);
                break;
            case REPLACE:
                res = bookingService.replace(actor,(DeclineReplaceMessage) input, null);
                break;
            case AMEND:
                res = bookingService.amend(actor,(BookingRequestContract) input, null);
                break;
            case CANCEL:
                res = bookingService.cancel(actor,(CancelMessage) input, null);
                break;
        }

        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
        Assert.assertEquals(res.getBooking(), booking);
        Assert.assertEquals(res.getBooking().calcState(), expectedState);
        Assert.assertNotNull(res.getBooking().getExpiresOn());
        Assert.assertNotNull(res.getBooking().getChannel());
        Assert.assertEquals(res.getBooking().getChannel(), Channel.WEB);
        Assert.assertFalse(res.getBooking().isNonInttraBooking());

        List<BookingDetail> details = res.getBooking().getDetails();
        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() > 0);
        int last = details.size() - 1;
        Assert.assertEquals(
                details.get(last).getBookingId(), res.getBooking().getBookingId());
        Assert.assertTrue(details.get(last).getSequenceNumber().endsWith(res.getBooking().getInttraReferenceNumber()));
        Assert.assertEquals(details.get(last).getPayload(), input);
        Assert.assertEquals(details.get(last).getVersion(), Integer.valueOf(1));
        Assert.assertNotNull(details.get(last).getAudit());
        Assert.assertNotNull(details.get(last).getChannel());
        Assert.assertTrue(details.stream().allMatch(x -> x.getExpiresOn() != null));
        Date bExpiresOn = res.getBooking().getExpiresOn();
        Assert.assertTrue(
                details.stream().allMatch(x -> x.getExpiresOn().equals(bExpiresOn)));
        Assert.assertFalse(details.get(last).isNonInttraBooking());

        if(expectedState.isCarrierStatus()){
            Mockito.verify(bookingLocator, Mockito.times(1))
                    .getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input));
        }
        else {
            Mockito.verify(bookingLocator, Mockito.times(1))
                    .getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input));
        }
        Mockito.verify(bookingDetailDao)
                .save(Mockito.eq(details.get(details.size() - 1)));
        Mockito.verify(bookingEventRelay)
                .bookingWasUpdated(Mockito.eq(res.getBooking()),
                        Mockito.any(ValidationContext.class));
        Mockito.verifyNoMoreInteractions(bookingDetailDao, bookingEventRelay);
    }

    public ValidationContext getContext(BookingState expectedState,LocationType locationType,Integer locationId,String locationIdentifier,Integer countryId, String countryIdentifier) throws Exception {

        InttraPrincipal actor = mock(InttraPrincipal.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId =
                expectedState.isCarrierStatus() ? carrierId : TestSupport.genRandomString("SHIPPER_");

        Integer requestorId = TestSupport.getRandomNumber();

        // XXX not correct -- the input needs to track to the proposed state
        Contract input = expectedState.isCarrierStatus()
                ? mock(ConfirmPendingMessage.class)
                : mock(BookingRequestContract.class);
        when(input.getCarrierId()).thenReturn(carrierId);
        when(input.getBookerId()).thenReturn(bookerId);
        when(input.getBookingStateValue()).thenReturn(expectedState);
        when(actor.getCompanyId()).thenReturn(requestorId);
        when(input.getChannel()).thenReturn(Channel.WEB);

        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyName1("Requestor")
                .build();

        when(input.getBooker()).thenReturn(booker);
        when(input.getCarrier()).thenReturn(carrier);

        bookingLocator = mock(BookingLocator.class);
        partyLocator = mock(PartyLocator.class);
        bookingDetailDao = mock(BookingDetailDao.class);
        locationEnrichment = mock(LocationEnrichment.class);
        setup();

        when(partyLocator.resolveParty(input.getBooker(), INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(), carrierId)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);

        doNothing().when(partyValidations).verifyBooker(any(), any(), any());
        doNothing().when(partyValidations).verifyCarrier(any(), any(), any());

        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        when(bookingDetailDao.save(Mockito.any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {

                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });
        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);
        Geography geography = new Geography();
        geography.setLocationId(locationId);
        Country country = new Country();
        country.setIdentifiers(new ArrayList<>());
        country.setId(countryId);
        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(locationType, geography,country,locationIdentifier,countryIdentifier);
        LocationAdditionalInfo tranLocation2 = new LocationAdditionalInfo(LocationType.PlaceOfReceipt, geography,country,locationIdentifier,countryIdentifier);
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), any(), any())).thenReturn(CollectionSupport.list(tranLocation1,tranLocation2));
        return validationService.buildValidationContext(actor, input,null);
    }

    private Contract getContract(BookingState state, SimpleParty booker, SimpleParty carrier, SimpleParty requestor, String inttraReferenceNumber) {
        Contract input;
        switch (state) {
            case REQUEST:
            case AMEND:
                BookingRequestContract request = new BookingRequestContract();

                BookingState stateType = (state==BookingState.REQUEST)?
                        BookingState.REQUEST : BookingState.AMEND;
                request.setBookingState(stateType);
                request.addTransactionParty(booker);
                request.addTransactionParty(carrier);
                request.addTransactionParty(requestor);
                input = request;
                break;

            case CONFIRM:
            case PENDING:
                ConfirmPendingMessage confirm = new ConfirmPendingMessage();
                confirm.setBookingState(state);
                confirm.addTransactionParty(booker);
                confirm.addTransactionParty(carrier);
                confirm.addTransactionParty(requestor);
                confirm.setInttraReference(inttraReferenceNumber);
                confirm.setCarrierReasonForChange(CollectionSupport.list(TestSupport.genRandomString("CARRIER_REASON_FOR_CHANGE_")));
                input = confirm;
                break;
            case REPLACE:
            case DECLINE:
                DeclineReplaceMessage declineReplaceMessage = new DeclineReplaceMessage();
                declineReplaceMessage.setBookingState(state);
                declineReplaceMessage.addTransactionParty(booker);
                declineReplaceMessage.addTransactionParty(carrier);
                declineReplaceMessage.addTransactionParty(requestor);
                declineReplaceMessage.setInttraReference(inttraReferenceNumber);
                input = declineReplaceMessage;
                break;
            case CANCEL:
                CancelMessage cancel = new CancelMessage();
                cancel.addTransactionParty(booker);
                cancel.addTransactionParty(carrier);
                cancel.addTransactionParty(requestor);
                cancel.setInttraReference(inttraReferenceNumber);
                input = cancel;
                break;
            default:
                throw new RuntimeException("Bad State: " + state);
        }
        return input;
    }

    @Test
    public void testGetBookingNotInPartiesWithAcccess() throws Exception {

        String inttraReferenceNumber = TestSupport.genRandomString("INTTRA_REFERENCE_");

        Booking booking = mock(Booking.class);
        when(booking.getInttraReferenceNumber()).thenReturn(inttraReferenceNumber);
        when(booking.calcAllCompanyIdsWithAccess()).thenReturn(CollectionSupport.set("888999"));

        bookingLocator = mock(BookingLocator.class);
        setup();
        when(bookingLocator.findByInttraReferenceNumber(Mockito.eq(inttraReferenceNumber))).thenReturn(booking);

        InttraPrincipal actor0 = TestSupport.genRandomUser(888999, "BOOKING_CPD");
        InttraPrincipal actor1 = TestSupport.genRandomUser(888998, "BOOKING_CPD");

        Booking bookingForActor0 = bookingService.getBooking(actor0, inttraReferenceNumber);
        Assert.assertNotNull(bookingForActor0);

        Booking bookingForActor1 = bookingService.getBooking(actor1, inttraReferenceNumber);
        Assert.assertNull(bookingForActor1);

        Mockito.verify(booking, Mockito.times(2)).calcAllCompanyIdsWithAccess();
    }

    @Test
    public void testGetBookingsNotInPartiesWithAccess() {

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        Booking booking = mock(Booking.class);
        when(booking.getCarrierId()).thenReturn(carrierId);
        when(booking.getCarrierReferenceNumber()).thenReturn(carrierReferenceNumber);
        when(booking.calcAllCompanyIdsWithAccess()).thenReturn(CollectionSupport.set("888999"));

        bookingLocator = mock(BookingLocator.class);
        setup();
        when(bookingLocator.findByCarrierIdAndCarrierReferenceNumber(Mockito.eq(carrierId), Mockito.eq(carrierReferenceNumber))).thenReturn(CollectionSupport.list(booking));

        InttraPrincipal actor0 = TestSupport.genRandomUser(888999, "BOOKING_CPD");
        InttraPrincipal actor1 = TestSupport.genRandomUser(888998, "BOOKING_CPD");

        List<Booking> bookingsForActor0 = bookingService.getBookings(actor0, carrierId, carrierReferenceNumber);
        Assert.assertNotNull(bookingsForActor0);
        Assert.assertEquals(bookingsForActor0.size(), 1);

        List<Booking> bookingsForActor1 = bookingService.getBookings(actor1, carrierId, carrierReferenceNumber);
        Assert.assertNotNull(bookingsForActor1);
        Assert.assertEquals(bookingsForActor1.size(), 0);

        Mockito.verify(booking, Mockito.times(2)).calcAllCompanyIdsWithAccess();

        Mockito.verifyNoMoreInteractions(booking);


    }

    static <E extends Contract> BookingDetail mockDetailAndPayload(E payload, String inttraReference, BookingState state, String bookerId, String carrierId) {

        BookingDetail detail = mock(BookingDetail.class);
        when(detail.getPayload()).thenReturn(payload);
        when(detail.getState()).thenReturn(state);
        when(detail.getInttraReferenceNumber()).thenReturn(inttraReference);
        when(detail.getCarrierId()).thenReturn(carrierId);
        when(detail.getBookerId()).thenReturn(bookerId);

        return detail;
    }

    @Test
    public void testSplitConfirm() throws Exception {

        String originalBookingId = BookingService.calcBookingId();
        String originalInttraReference = TestSupport.genRandomString("INTTRA_REFERENCE_");
        String originalCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
        String splitCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setReferences(CollectionSupport.list(new BCReference(BCReferenceType.CarrierSourceBookingNumber, originalCarrierReferenceNumber)));
        confirm.setChannel(Channel.WEB);

        setupSplit(originalBookingId, originalInttraReference, originalCarrierReferenceNumber, splitCarrierReferenceNumber, confirm, null);

        InttraPrincipal actor = TestSupport.genRandomUser(888999, "BOOKING_CPD");
        ValidationContext context = validationService.validate(actor, confirm,null);
        BookingResult result = bookingService.doSplit(actor, confirm, null, context);
        String splitInttraReference = result.getBooking().getInttraReferenceNumber();

        Assert.assertEquals(result.getBooking().calcCarrierSourceBookingNumber(), originalCarrierReferenceNumber);

        verifySplit(originalBookingId, originalInttraReference, originalCarrierReferenceNumber, splitInttraReference, splitCarrierReferenceNumber, result, BookingState.CONFIRM);
    }

    @Test
    public void testSplitPending() throws Exception {

        String originalBookingId = BookingService.calcBookingId();
        String originalInttraReference = TestSupport.genRandomString("INTTRA_REFERENCE_");
        String originalCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");
        String splitCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        ConfirmPendingMessage pending = new ConfirmPendingMessage();
        pending.setBookingState(BookingState.PENDING);
        pending.setReferences(CollectionSupport.list(new BCReference(BCReferenceType.CarrierSourceBookingNumber, originalCarrierReferenceNumber)));
        pending.setChannel(Channel.WEB);

        setupSplit(originalBookingId, originalInttraReference, originalCarrierReferenceNumber, splitCarrierReferenceNumber, pending, null);

        InttraPrincipal actor = TestSupport.genRandomUser(888999, "BOOKING_CPD");
        ValidationContext context = validationService.validate(actor, pending,null);
        BookingResult result = bookingService.doSplit(actor, pending, null, context);
        String splitInttraReference = result.getBooking().getInttraReferenceNumber();

        Assert.assertEquals(result.getBooking().calcCarrierSourceBookingNumber(), originalCarrierReferenceNumber);

        verifySplit(originalBookingId, originalInttraReference, originalCarrierReferenceNumber, splitInttraReference, splitCarrierReferenceNumber, result, BookingState.PENDING);
    }

    @Test
    public void testSplitDecline() throws Exception {

        String originalBookingId = BookingService.calcBookingId();
        String originalInttraReference = TestSupport.genRandomString("INTTRA_REFERENCE_");
        String splitCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        decline.setChannel(Channel.WEB);

        setupSplit(originalBookingId, originalInttraReference, null, splitCarrierReferenceNumber, null, decline);

        InttraPrincipal actor = TestSupport.genRandomUser(888999, "BOOKING_CPD");
        BookingResult result = bookingService.decline(actor, decline, null);
        String splitInttraReference = result.getBooking().getInttraReferenceNumber();

        verifySplit(originalBookingId, originalInttraReference, null, splitInttraReference, splitCarrierReferenceNumber, result, BookingState.DECLINE);

    }

    private void setupSplit(String originalBookingId, String originalInttraReference, String originalCarrierReferenceNumber, String splitCarrierReferenceNumber,
                            ConfirmPendingMessage confirm, DeclineReplaceMessage decline) throws Exception {

        TransactionParty carrier = SimpleParty.builder().partyRole(PartyRole.Carrier).partyScac("0BEL").partyName1(TestSupport.genRandomString("CARRIER_")).partyINTTRACompanyId("888999").build();
        TransactionParty booker = SimpleParty.builder().partyRole(PartyRole.Booker).partyName1(TestSupport.genRandomString("BOOKER_")).partyINTTRACompanyId("999999").build();

        if (confirm != null) {
            confirm.setInttraReference(originalInttraReference);
            confirm.setCarrierReferenceNumber(splitCarrierReferenceNumber);
            confirm.addTransactionParties(carrier);
            confirm.addTransactionParties(booker);
            confirm.setSplit(true);
        }
        else if (decline != null) {
            decline.setInttraReference(originalInttraReference);
            decline.setCarrierReferenceNumber(splitCarrierReferenceNumber);
            decline.addTransactionParty(carrier);
            decline.addTransactionParty(booker);
            decline.setSplit(true);
        }
        setupSplit(originalBookingId, originalInttraReference, originalCarrierReferenceNumber, splitCarrierReferenceNumber, carrier, booker);
    }

    private void setupSplit(String originalBookingId, String originalInttraReference, String originalCarrierReferenceNumber, String splitCarrierReferenceNumber,
                            TransactionParty carrier, TransactionParty booker) throws Exception {

        Booking original = mock(Booking.class);
        when(original.getBookingId()).thenReturn(originalBookingId);

        EnrichedAttributes attributes = mock(EnrichedAttributes.class);

        BookingRequestContract request = new BookingRequestContract();
        request.addTransactionParty(carrier);
        request.addTransactionParty(booker);
        request.setBookingState(BookingState.REQUEST);
        BookingDetail detail0 = mockDetailAndPayload(request, originalInttraReference, BookingState.REQUEST, "999999", "888999");

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.addTransactionParty(carrier);
        confirm.addTransactionParty(booker);
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setCarrierReferenceNumber(originalCarrierReferenceNumber);
        confirm.setInttraReference(originalInttraReference);
        BookingDetail detail1 = mockDetailAndPayload(confirm, originalInttraReference, BookingState.CONFIRM, "999999", "888999");
        when(detail1.getCarrierReferenceNumber()).thenReturn(originalCarrierReferenceNumber);
        when(detail1.getEnrichedAttributes()).thenReturn(attributes);

        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.addTransactionParty(carrier);
        decline.addTransactionParty(booker);
        decline.setBookingState(BookingState.DECLINE);
        decline.setCarrierReferenceNumber(originalCarrierReferenceNumber);
        decline.setInttraReference(originalInttraReference);
        BookingDetail detail2 = mockDetailAndPayload(decline, originalInttraReference, BookingState.DECLINE, "999999", "888999");
        when(detail2.getCarrierReferenceNumber()).thenReturn(originalCarrierReferenceNumber);
        when(detail2.getEnrichedAttributes()).thenReturn(attributes);

        when(original.getInttraReferenceNumber()).thenReturn(originalInttraReference);
        when(original.getCarrierReferenceNumber()).thenReturn(originalCarrierReferenceNumber);
        when(original.calcCarrierReferenceNumber()).thenReturn(originalCarrierReferenceNumber);
        when(original.getDetails()).thenReturn(CollectionSupport.list(detail0, detail1, detail2));
        when(original.calcState()).thenReturn(BookingState.REQUEST);

        bookingLocator = mock(BookingLocator.class);
        setup();
        if (originalInttraReference != null) {
            when(bookingLocator.getBooking(Mockito.any(), Mockito.any(), Mockito.any())).thenReturn(original);
        }
        when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenAnswer(new Answer<TransactionParty>() {
            @Override
            public TransactionParty answer(InvocationOnMock invocation) throws Throwable {
                return invocation.getArgument(0);
            }
        });

        when(partyLocator.resolveCarrier(Mockito.any())).thenAnswer(new Answer<TransactionParty>() {
            @Override
            public TransactionParty answer(InvocationOnMock invocation) throws Throwable {
                return invocation.getArgument(0);
            }
        });
        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);
    }

    private void verifySplit(String originalBookingId, String originalInttraReference, String originalCarrierReferenceNumber, String splitInttraReference,
                             String splitCarrierReferenceNumber, BookingResult result, BookingState expectedState) throws Exception {
        Assert.assertNotNull(result);
        Assert.assertEquals(result.getDisposition(), BookingDisposition.APPLIED);
        Assert.assertNotNull(result.getBookingDetails());

        Booking split = result.getBooking();
        Assert.assertNotEquals(split.getInttraReferenceNumber(), originalInttraReference);
        Assert.assertEquals(split.calcState(), expectedState);
        Assert.assertEquals(split.getOriginalInttraReferenceNumber(), originalInttraReference);

        List<BookingDetail> splitDetails = split.getDetails();
        Assert.assertEquals(splitDetails.size(), 3);
        Assert.assertEquals(splitDetails.get(0).getState(), BookingState.REQUEST);
        Assert.assertEquals(splitDetails.get(1).getState(), BookingState.CONFIRM);
        Assert.assertEquals(splitDetails.get(2).getState(), expectedState);

        Assert.assertTrue(splitDetails.stream().allMatch(x -> x.getInttraReferenceNumber().equals(splitInttraReference)));
        Assert.assertTrue(splitDetails.stream().allMatch(x -> x.getCarrierReferenceNumber().equals(splitCarrierReferenceNumber)));
        Assert.assertTrue(splitDetails.stream().allMatch(x -> !x.getBookingId().equals(originalBookingId)));
        Assert.assertTrue(splitDetails.stream().allMatch(x -> x.getPayload().getInttraReference().equals(splitInttraReference)),
                String.format("Got %s, expected %s", splitDetails.stream().map(x -> x.getPayload().getInttraReference()).collect(Collectors.toList()), splitInttraReference));

        Mockito.verify(bookingDetailDao).save(Mockito.eq(splitDetails.get(0)));
        Mockito.verify(bookingDetailDao).save(Mockito.eq(splitDetails.get(1)));
        Mockito.verify(bookingDetailDao).save(Mockito.eq(splitDetails.get(2)));

        Mockito.verifyNoMoreInteractions(bookingDetailDao);

    }

    @Test
    public void testDeleteConfirm() throws Exception {
        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
        TransactionParty carrier = SimpleParty.builder().partyRole(PartyRole.Carrier).partyScac("0BEL").partyName1(TestSupport.genRandomString("CARRIER_")).partyINTTRACompanyId("888999").build();
        TransactionParty booker = SimpleParty.builder().partyRole(PartyRole.Booker).partyName1(TestSupport.genRandomString("BOOKER_")).partyINTTRACompanyId("999999").build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setCarrierReferenceNumber(carrierReferenceNumber);
        confirm.addTransactionParty(carrier);
        confirm.addTransactionParty(booker);
        confirm.setChannel(Channel.EDI);
        setup();
        when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenAnswer(new Answer<TransactionParty>() {
            @Override
            public TransactionParty answer(InvocationOnMock invocation) throws Throwable {
                return invocation.getArgument(0);
            }
        });
        when(partyLocator.resolveCarrier(confirm.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveParty(booker, carrier.getPartyId(), null)).thenReturn(booker);



        InttraPrincipal actor = TestSupport.genRandomClient(888999, "BOOKING_CPD");
        BookingResult result = bookingService.confirm(actor, confirm, new MetaData());

        Assert.assertNotNull(result);
        Assert.assertEquals(result.getDisposition(), BookingDisposition.APPLIED);
        Booking booking = result.getBooking();
        when(bookingLocator.findByInttraReferenceNumber(booking.getInttraReferenceNumber())).thenReturn(booking);
        BookingResult deleteResult = bookingService.delete(booking.getInttraReferenceNumber());
        DynamoHashAndSortKey<String, String> id = BookingDetail.builder()
                .bookingId(booking.getBookingId())
                .sequenceNumber(booking.getLatestCarrierBookingDetail().getSequenceNumber())
                .build();
        Mockito.verify(bookingDetailDao).deleteById(Mockito.eq(id));
        Assert.assertEquals(deleteResult.getDisposition(), BookingDisposition.DELETED);
    }

    @Test
    public void testIgnoreEquivalentPending() throws Exception {
        testIsIgnored(BookingState.PENDING, BookingState.PENDING);
    }

    @Test
    public void testIgnoreEquivalentConfirm() throws Exception {
        testIsIgnored(BookingState.CONFIRM, BookingState.CONFIRM);
    }

    @Test
    public void testIgnoreNonInttraSplit() throws Exception {

        String originalCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");
        String splitCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setChannel(Channel.EDI);
        confirm.getTransactionParties().add(TransactionParty.builder().partyRole(PartyRole.CustomsBroker.toString()).build());
        setupSplit(null, null, originalCarrierReferenceNumber, splitCarrierReferenceNumber, confirm, null);

        Assert.assertTrue(confirm.getTransactionParties().stream()
                .filter(party->party.getPartyRole().equalsIgnoreCase(PartyRole.CustomsBroker.toString())).findAny().isPresent());

        InttraPrincipal actor = TestSupport.genRandomClient(888999, "BOOKING_CPD");
        BookingResult result = bookingService.confirm(actor, confirm, new MetaData());

        Assert.assertNotNull(result);
        Assert.assertEquals(result.getDisposition(), BookingDisposition.IGNORED);
        Mockito.verifyNoMoreInteractions(outboundService, bookingDetailDao);
    }

    @Test
    public void testProcessNonInttraDecline() throws Exception {

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        TransactionParty carrier = SimpleParty.builder().partyRole(PartyRole.Carrier).partyScac("0BEL").partyName1(TestSupport.genRandomString("CARRIER_")).partyINTTRACompanyId("888999").build();
        TransactionParty booker = SimpleParty.builder().partyRole(PartyRole.Booker).partyName1(TestSupport.genRandomString("BOOKER_")).partyINTTRACompanyId("999999").build();

        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        decline.setCarrierReferenceNumber(carrierReferenceNumber);
        decline.addTransactionParty(carrier);
        decline.addTransactionParty(booker);
        decline.setChannel(Channel.EDI);
        setup();
        when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenAnswer(new Answer<TransactionParty>() {
            @Override
            public TransactionParty answer(InvocationOnMock invocation) throws Throwable {
                return invocation.getArgument(0);
            }
        });
        when(partyLocator.resolveCarrier(decline.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveParty(booker, carrier.getPartyId(), null)).thenReturn(booker);


        InttraPrincipal actor = TestSupport.genRandomClient(888999, "BOOKING_CPD");
        BookingResult result = bookingService.decline(actor, decline, new MetaData());

        Assert.assertNotNull(result);
        Assert.assertEquals(result.getDisposition(), BookingDisposition.APPLIED);
        Booking booking = result.getBooking();
        Assert.assertNotNull(booking);
        Assert.assertNotNull(booking.getInttraReferenceNumber());
        Assert.assertEquals(booking.calcState(), BookingState.DECLINE);

        Mockito.verify(outboundService).processOutbound(Mockito.eq(result.getBooking()), Mockito.any(MetaData.class), Mockito.any(List.class),nullable(String.class));

    }

    @Test
    public void testProcessNonInttraConfirm() throws Exception {

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        TransactionParty carrier = SimpleParty.builder().partyRole(PartyRole.Carrier).partyScac("0BEL").partyName1(TestSupport.genRandomString("CARRIER_")).partyINTTRACompanyId("888999").build();
        TransactionParty booker = SimpleParty.builder().partyRole(PartyRole.Booker).partyName1(TestSupport.genRandomString("BOOKER_")).partyINTTRACompanyId("999999").build();

        ConfirmPendingMessage confirm = new ConfirmPendingMessage();
        confirm.setBookingState(BookingState.CONFIRM);
        confirm.setCarrierReferenceNumber(carrierReferenceNumber);
        confirm.addTransactionParty(carrier);
        confirm.addTransactionParty(booker);
        confirm.setChannel(Channel.EDI);
        setup();
        when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenAnswer(new Answer<TransactionParty>() {
            @Override
            public TransactionParty answer(InvocationOnMock invocation) throws Throwable {
                return invocation.getArgument(0);
            }
        });

        when(partyLocator.resolveCarrier(carrier)).thenReturn(carrier);
        when(partyLocator.resolveParty(booker, carrier.getPartyId(), null)).thenReturn(booker);


        InttraPrincipal actor = TestSupport.genRandomClient(888999, "BOOKING_CPD");
        BookingResult result = bookingService.confirm(actor, confirm, new MetaData());

        Assert.assertNotNull(result);
        Assert.assertEquals(result.getDisposition(), BookingDisposition.APPLIED);
        Booking booking = result.getBooking();
        Assert.assertNotNull(booking);
        Assert.assertNotNull(booking.getInttraReferenceNumber());
        Assert.assertEquals(booking.calcState(), BookingState.CONFIRM);

        Mockito.verify(outboundService).processOutbound(Mockito.eq(result.getBooking()), Mockito.any(MetaData.class), Mockito.any(List.class),nullable(String.class));

    }

    @Test
    public void testProcessNonInttraPending() throws Exception {

        String carrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_");

        TransactionParty carrier = SimpleParty.builder().partyRole(PartyRole.Carrier).partyScac("0BEL").partyName1(TestSupport.genRandomString("CARRIER_")).partyINTTRACompanyId("888999").build();
        TransactionParty booker = SimpleParty.builder().partyRole(PartyRole.Booker).partyName1(TestSupport.genRandomString("BOOKER_")).partyINTTRACompanyId("999999").build();

        ConfirmPendingMessage pending = new ConfirmPendingMessage();
        pending.setBookingState(BookingState.PENDING);
        pending.setCarrierReferenceNumber(carrierReferenceNumber);
        pending.addTransactionParty(carrier);
        pending.addTransactionParty(booker);
        pending.setChannel(Channel.EDI);
        setup();
        when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenAnswer(new Answer<TransactionParty>() {
            @Override
            public TransactionParty answer(InvocationOnMock invocation) throws Throwable {
                return invocation.getArgument(0);
            }
        });
        when(partyLocator.resolveCarrier(pending.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveParty(booker, carrier.getPartyId(), null)).thenReturn(booker);

        InttraPrincipal actor = TestSupport.genRandomClient(888999, "BOOKING_CPD");
        BookingResult result = bookingService.pending(actor, pending, new MetaData());

        Assert.assertNotNull(result);
        Assert.assertEquals(result.getDisposition(), BookingDisposition.APPLIED);
        Booking booking = result.getBooking();
        Assert.assertNotNull(booking);
        Assert.assertNotNull(booking.getInttraReferenceNumber());
        Assert.assertEquals(booking.calcState(), BookingState.PENDING);

        Mockito.verify(outboundService).processOutbound(Mockito.eq(result.getBooking()), Mockito.any(MetaData.class), Mockito.any(List.class),nullable(String.class));

    }

    @Test
    public void testTruncateStringsToMaxLength() throws Exception {
        String originalBookingId = BookingService.calcBookingId();
        String originalInttraReference = TestSupport.genRandomString("INTTRA_REFERENCE_");
        String splitCarrierReferenceNumber = TestSupport.genRandomString("CARRIER_REFERENCE_NUMBER_");

        DeclineReplaceMessage decline = new DeclineReplaceMessage();
        decline.setBookingState(BookingState.DECLINE);
        decline.setChannel(Channel.WEB);

        setupSplit(originalBookingId, originalInttraReference, null, splitCarrierReferenceNumber, null, decline);
        String longInputString = "LongStringBeyondMaxLength1234567890abcdefghijklmnopqrstuvwxyz";
        String inputString = "LongStringBeyondMaxLength1234567890abcdefghijklmnopqrstuvwxyz12345678912345";
        String resultTruncatedString = "LongStringBeyondMaxLength1234567890";
        String truncatedStr_70Char = "LongStringBeyondMaxLength1234567890abcdefghijklmnopqrstuvwxyz123456789";
        Contact contact = new Contact();
        contact.setName(longInputString);
        contact.setContactType(ContactType.InformationContact);
        Address address = Address.builder().
                unstructuredAddress01(longInputString).
                unstructuredAddress02(longInputString).
                unstructuredAddress03(longInputString).
                unstructuredAddress04(longInputString).
                street01(longInputString).
                street02(longInputString).
                city(longInputString).
                state(inputString).
                postalCode(longInputString).
                build();

        decline.getParties().forEach(party -> {
            party.setPartyINTTRACompanyId(longInputString);
            party.setPartyAlias(longInputString);
            party.setPartyName1(longInputString);
            party.setPartyName2(longInputString);
            party.setDunsNumber(longInputString);
            party.setPassThroughCode(longInputString);
            party.setContacts(Arrays.asList(contact));
            party.setAddress(address);
        });

        InttraPrincipal actor = TestSupport.genRandomUser(888999, "BOOKING_CPD");
        BookingResult result = bookingService.decline(actor, decline, null);
        String splitInttraReference = result.getBooking().getInttraReferenceNumber();

        TransactionParty tp = (TransactionParty) result.getBooking().getLatestCarrierBookingDetail().getPayload().getParties().get(0);
        Assert.assertNotNull(tp);
        Assert.assertEquals(tp.getPartyINTTRACompanyId(), resultTruncatedString);
        Assert.assertEquals(tp.getPartyAlias(), resultTruncatedString);
        Assert.assertEquals(tp.getPartyName1(), resultTruncatedString);
        Assert.assertEquals(tp.getPartyName2(), resultTruncatedString);
        Assert.assertEquals(tp.getDunsNumber(), resultTruncatedString);
        Assert.assertEquals(tp.getPassThroughCode(), resultTruncatedString);
        Assert.assertEquals(tp.getAddress().getUnstructuredAddress01(), resultTruncatedString);
        Assert.assertEquals(tp.getAddress().getUnstructuredAddress02(), resultTruncatedString);
        Assert.assertEquals(tp.getAddress().getUnstructuredAddress03(), resultTruncatedString);
        Assert.assertEquals(tp.getAddress().getUnstructuredAddress04(), resultTruncatedString);
        Assert.assertEquals(tp.getAddress().getStreet01(), resultTruncatedString);
        Assert.assertEquals(tp.getAddress().getStreet02(), resultTruncatedString);
        Assert.assertEquals(tp.getAddress().getCity(), resultTruncatedString);
        Assert.assertEquals(tp.getAddress().getState(), truncatedStr_70Char);
        //Postcal code is maxLen 17
        Assert.assertEquals(tp.getAddress().getPostalCode(), resultTruncatedString.substring(0, 17));
        if(tp.getContacts().size() > 0) {
            Assert.assertEquals(tp.getContacts().get(0).getName(), resultTruncatedString);
        }
    }

    @Test(expectedExceptions = AmazonDynamoDBException.class,
            expectedExceptionsMessageRegExp = "The supplied Item contains a null AttributeValue(?s).*")
    void testDynamoException(){

        User actor = mock(User.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();

        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyINTTRACompanyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyINTTRACompanyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyINTTRACompanyId(requestorId.toString())
                .partyName1("Requestor")
                .build();
        Contract input = getContract(BookingState.CONFIRM, booker, carrier, requestor, null);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(),carrierId)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER, null)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(),carrierId, null)).thenReturn(booker);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        when(bookingDetailDao.save(Mockito.any(BookingDetail.class)))
                .thenThrow(new AmazonDynamoDBException("The supplied Item contains a null AttributeValue"));

        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), any(), any())).thenReturn(CollectionSupport.list(tranLocation1));

        input.setChannel(Channel.WEB);
        ValidationContext context = validationService.buildValidationContext(actor, input,null);

        bookingService.create(
                input,
                null,
                null,
                context,
                BookingState.CONFIRM);
    }

    @Test
    void testDynamoRetry2Successful(){

        User actor = mock(User.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();

        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyINTTRACompanyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyINTTRACompanyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyINTTRACompanyId(requestorId.toString())
                .partyName1("Requestor")
                .build();
        Contract input = getContract(BookingState.CONFIRM, booker, carrier, requestor, null);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(),carrierId)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER, null)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(),carrierId, null)).thenReturn(booker);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        when(bookingDetailDao.save(Mockito.any(BookingDetail.class)))
                .thenThrow(new AmazonDynamoDBException("The supplied Item contains a null AttributeValue"))
                .thenAnswer(
                        new Answer<BookingDetail>() {
                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });

        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), any(), any())).thenReturn(CollectionSupport.list(tranLocation1));

        input.setChannel(Channel.WEB);
        ValidationContext context = validationService.buildValidationContext(actor, input,null);

        bookingService.create(
                input,
                null,
                null,
                context,
                BookingState.CONFIRM);

        Mockito.verify(bookingDetailDao, Mockito.times(2)).save(Mockito.any(BookingDetail.class));
        Mockito.verifyNoMoreInteractions(bookingDetailDao);
    }

    @Test
    void testDynamoRetry3Successful(){

        User actor = mock(User.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();

        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyINTTRACompanyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyINTTRACompanyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyINTTRACompanyId(requestorId.toString())
                .partyName1("Requestor")
                .build();
        Contract input = getContract(BookingState.CONFIRM, booker, carrier, requestor, null);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(),carrierId)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER, null)).thenReturn(booker);
        when(partyLocator.resolveParty(input.getBooker(),carrierId, null)).thenReturn(booker);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        when(bookingDetailDao.save(Mockito.any(BookingDetail.class)))
                .thenThrow(new AmazonDynamoDBException("The supplied Item contains a null AttributeValue"))
                .thenThrow(new AmazonDynamoDBException("The supplied Item contains a null AttributeValue"))
                .thenAnswer(
                        new Answer<BookingDetail>() {
                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });

        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), any(), any())).thenReturn(CollectionSupport.list(tranLocation1));

        input.setChannel(Channel.WEB);
        ValidationContext context = validationService.buildValidationContext(actor, input,null);

        bookingService.create(
                input,
                null,
                null,
                context,
                BookingState.CONFIRM);

        Mockito.verify(bookingDetailDao, Mockito.times(3)).save(Mockito.any(BookingDetail.class));
        Mockito.verifyNoMoreInteractions(bookingDetailDao);
    }

    @Test
    public void testReinstateDecline(){
        testReinstate(BookingState.DECLINE,BookingState.CONFIRM);
    }


    void testReinstate(BookingState currentState, BookingState expectedState) {

        Contract input;
        OffsetDateTime now = OffsetDateTime.now();

        InttraPrincipal actor = mock(InttraPrincipal.class);


        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();
        Date expiresOn = BookingService.calcExpiresOn(now);
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");


        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyName1("Requestor")
                .build();

        input = getContract(expectedState, booker, carrier, requestor, inttraReferenceNumber);

        when(actor.getCompanyId()).thenReturn(requestorId);

        when(bookingDetailDao.save(any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {
                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });
        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        /*Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.mock(Party.class),bookerId))
                .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));*/
        SimpleParty bookerParty = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1(bookerId)
                .build();
        when(partyLocator.resolveParty(Mockito.any(Party.class),Mockito.eq(INTTRA_ALIAS_OWNER)))
                .thenReturn(bookerParty);

        Contract prior = getContract(currentState, bookerParty, carrier, requestor, inttraReferenceNumber);
        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, prior, expiresOn);
        detail.setState(currentState);
        detail.setChannel(Channel.WEB);
        detail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(detail.getPayload().getTransactionParties())
                .build());
        Booking booking = new Booking(detail);

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
                .thenReturn(booking);
        when(bookingLocator.findByInttraReferenceNumber(eq(inttraReferenceNumber))).thenReturn(booking);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);
        when(partyLocator.resolveParty(any(),any(),any())).thenReturn(booker);

        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);


        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), eq(carrierId), eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input)))
                .thenReturn(booking);

        doCallRealMethod().when(bookingReinstatementService).validateReinstatement(any(),any(),any(),any());
        when(bookingLocator.findByBookerIdAndShipmentId(any(),any())).thenReturn(Collections.EMPTY_LIST);

        BookingResult res = null;
        input.setChannel(Channel.WEB);
        switch (expectedState) {
            case CONFIRM:
                res = bookingService.confirm(actor,(ConfirmPendingMessage) input, null);
                break;
            case PENDING:
                res = bookingService.pending(actor,(ConfirmPendingMessage) input, null);
                break;
            case DECLINE:
                res = bookingService.decline(actor,(DeclineReplaceMessage) input, null);
                break;
            case REPLACE:
                res = bookingService.replace(actor,(DeclineReplaceMessage) input, null);
                break;
            case AMEND:
                res = bookingService.amend(actor,(BookingRequestContract) input, null);
                break;
            case CANCEL:
                res = bookingService.cancel(actor,(CancelMessage) input, null);
                break;
        }

        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
        Assert.assertEquals(res.getBooking(), booking);
        Assert.assertEquals(res.getBooking().calcState(), expectedState);
        Assert.assertNotNull(res.getBooking().getExpiresOn());
        Assert.assertNotNull(res.getBooking().getChannel());
        Assert.assertEquals(res.getBooking().getChannel(), Channel.WEB);
        Assert.assertFalse(res.getBooking().isNonInttraBooking());

        List<BookingDetail> details = res.getBooking().getDetails();
        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() > 0);
        int last = details.size() - 1;
        Assert.assertEquals(
                details.get(last).getBookingId(), res.getBooking().getBookingId());
        Assert.assertTrue(details.get(last).getSequenceNumber().endsWith(res.getBooking().getInttraReferenceNumber()));
        Assert.assertEquals(details.get(last).getPayload(), input);
        Assert.assertEquals(details.get(last).getVersion(), Integer.valueOf(1));
        Assert.assertNotNull(details.get(last).getAudit());
        Assert.assertNotNull(details.get(last).getChannel());
        Assert.assertTrue(details.stream().allMatch(x -> x.getExpiresOn() != null));
        Date bExpiresOn = res.getBooking().getExpiresOn();
        Assert.assertTrue(
                details.stream().allMatch(x -> x.getExpiresOn().equals(bExpiresOn)));
        Assert.assertFalse(details.get(last).isNonInttraBooking());

        if(expectedState.isCarrierStatus()){
            Mockito.verify(bookingLocator, Mockito.times(1))
                    .getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input));
        }
        else {
            Mockito.verify(bookingLocator, Mockito.times(1))
                    .getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input));
        }
        Mockito.verify(bookingDetailDao)
                .save(Mockito.eq(details.get(details.size() - 1)));
        Mockito.verify(bookingEventRelay)
                .bookingWasUpdated(Mockito.eq(res.getBooking()),
                        Mockito.any(ValidationContext.class));
        Mockito.verifyNoMoreInteractions(bookingDetailDao, bookingEventRelay);
    }


    @Test
    public void testReinstateDeclineWithShipmentId(){


        ConfirmPendingMessage input;
        OffsetDateTime now = OffsetDateTime.now();

        InttraPrincipal actor = mock(InttraPrincipal.class);


        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();
        Date expiresOn = BookingService.calcExpiresOn(now);
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");


        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyName1("Requestor")
                .build();

        input = (ConfirmPendingMessage) getContract(BookingState.CONFIRM, booker, carrier, requestor, inttraReferenceNumber);
        input.getReferences().add(BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("carr_prvd").build());

        when(actor.getCompanyId()).thenReturn(requestorId);

        when(bookingDetailDao.save(any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {
                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });
        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        /*Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.mock(Party.class),bookerId))
                .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));*/
        SimpleParty bookerParty = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1(bookerId)
                .build();
        when(partyLocator.resolveParty(Mockito.any(Party.class),Mockito.eq(INTTRA_ALIAS_OWNER)))
                .thenReturn(bookerParty);

        Contract prior = getContract(BookingState.DECLINE, bookerParty, carrier, requestor, inttraReferenceNumber);
        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, prior, expiresOn);
        detail.setState(BookingState.DECLINE);
        detail.setChannel(Channel.WEB);
        detail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(detail.getPayload().getTransactionParties())
                .build());
        Booking booking = new Booking(detail);

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
                .thenReturn(booking);
        when(bookingLocator.findByInttraReferenceNumber(eq(inttraReferenceNumber))).thenReturn(booking);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);
        when(partyLocator.resolveParty(any(),any(),any())).thenReturn(booker);

        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);


        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), eq(carrierId), eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input)))
                .thenReturn(booking);

        doCallRealMethod().when(bookingReinstatementService).validateReinstatement(any(),any(),any(),any());
        when(bookingLocator.findByBookerIdAndShipmentId(any(),any())).thenReturn(Collections.EMPTY_LIST);

        input.setChannel(Channel.WEB);


        BookingResult res = bookingService.confirm(actor,(ConfirmPendingMessage) input, null);


        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
        Assert.assertEquals(res.getBooking(), booking);
        Assert.assertEquals(res.getBooking().calcState(), BookingState.CONFIRM);
        Assert.assertNotNull(res.getBooking().getExpiresOn());
        Assert.assertNotNull(res.getBooking().getChannel());
        Assert.assertEquals(res.getBooking().getChannel(), Channel.WEB);
        Assert.assertFalse(res.getBooking().isNonInttraBooking());

        List<BookingDetail> details = res.getBooking().getDetails();
        Assert.assertNotNull(details);
        Assert.assertTrue(details.size() > 0);
        int last = details.size() - 1;
        Assert.assertEquals(
                details.get(last).getBookingId(), res.getBooking().getBookingId());
        Assert.assertTrue(details.get(last).getSequenceNumber().endsWith(res.getBooking().getInttraReferenceNumber()));
        Assert.assertEquals(details.get(last).getPayload(), input);
        Assert.assertEquals(details.get(last).getVersion(), Integer.valueOf(1));
        Assert.assertNotNull(details.get(last).getAudit());
        Assert.assertNotNull(details.get(last).getChannel());
        Assert.assertTrue(details.stream().allMatch(x -> x.getExpiresOn() != null));
        Date bExpiresOn = res.getBooking().getExpiresOn();
        Assert.assertTrue(
                details.stream().allMatch(x -> x.getExpiresOn().equals(bExpiresOn)));
        Assert.assertFalse(details.get(last).isNonInttraBooking());

        Mockito.verify(bookingLocator, Mockito.times(1))
                .getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input));

        Mockito.verify(bookingDetailDao)
                .save(Mockito.eq(details.get(details.size() - 1)));
        Mockito.verify(bookingEventRelay)
                .bookingWasUpdated(Mockito.eq(res.getBooking()),
                        Mockito.any(ValidationContext.class));
        Mockito.verifyNoMoreInteractions(bookingDetailDao, bookingEventRelay);
    }


    @Test
    public void testReinstateDeclineWithInvalidPrvdShipmentId(){


        ConfirmPendingMessage input;
        OffsetDateTime now = OffsetDateTime.now();

        InttraPrincipal actor = mock(InttraPrincipal.class);


        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();
        Date expiresOn = BookingService.calcExpiresOn(now);
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");


        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyName1("Requestor")
                .build();

        input = (ConfirmPendingMessage) getContract(BookingState.CONFIRM, booker, carrier, requestor, inttraReferenceNumber);
        input.getReferences().add(BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("carr_prvd").build());

        when(actor.getCompanyId()).thenReturn(requestorId);

        when(bookingDetailDao.save(any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {
                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });
        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        /*Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.mock(Party.class),bookerId))
                .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));*/
        SimpleParty bookerParty = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1(bookerId)
                .build();
        when(partyLocator.resolveParty(Mockito.any(Party.class),Mockito.eq(INTTRA_ALIAS_OWNER)))
                .thenReturn(bookerParty);

        Contract prior = getContract(BookingState.DECLINE, bookerParty, carrier, requestor, inttraReferenceNumber);
        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, prior, expiresOn);
        detail.setState(BookingState.DECLINE);
        detail.setChannel(Channel.WEB);
        detail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(detail.getPayload().getTransactionParties())
                .build());
        Booking booking = new Booking(detail);

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
                .thenReturn(booking);
        when(bookingLocator.findByInttraReferenceNumber(eq(inttraReferenceNumber))).thenReturn(booking);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);
        when(partyLocator.resolveParty(any(),any(),any())).thenReturn(booker);

        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);


        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), eq(carrierId), eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input)))
                .thenReturn(booking);

        doCallRealMethod().when(bookingReinstatementService).validateReinstatement(any(),any(),any(),any());
        BookingDetail dummyActiveDetail = new BookingDetail("test","1542442",getContract(BookingState.DECLINE, bookerParty, carrier, requestor, inttraReferenceNumber),expiresOn);
        dummyActiveDetail.setState(BookingState.AMEND);
        when(bookingLocator.findByBookerIdAndShipmentId(any(),any())).
                thenReturn(Collections.singletonList(new Booking(dummyActiveDetail)));

        input.setChannel(Channel.WEB);

        try {
            BookingResult res = bookingService.confirm(actor, input, null);
        }catch(BookingValidationException e){
            Assert.assertTrue(e.getErrors().size()==1);
            Assert.assertTrue(e.getErrors().get(0).getCode().equalsIgnoreCase("221001"));
        }
    }

    @Test
    public void testReinstateDeclineWithInvalidCustomerShipmentId(){


        ConfirmPendingMessage input;
        OffsetDateTime now = OffsetDateTime.now();

        InttraPrincipal actor = mock(InttraPrincipal.class);


        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();
        Date expiresOn = BookingService.calcExpiresOn(now);
        String inttraReferenceNumber = TestSupport.genRandomString("INTTRARef_");


        SimpleParty booker  = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1("Booker")
                .build();
        SimpleParty carrier  = SimpleParty.builder()
                .partyRole(Carrier)
                .partyId(carrierId)
                .partyName1("carrier")
                .build();
        SimpleParty requestor = SimpleParty.builder()
                .partyRole(Requestor)
                .partyId(requestorId.toString())
                .partyName1("Requestor")
                .build();

        input = (ConfirmPendingMessage) getContract(BookingState.CONFIRM, booker, carrier, requestor, inttraReferenceNumber);
       // input.getReferences().add(BCReference.builder().referenceType(BCReferenceType.ShipmentID).referenceValue("carr_prvd").build());

        when(actor.getCompanyId()).thenReturn(requestorId);

        when(bookingDetailDao.save(any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {
                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });
        when(config.getDynamoExceptionMaxRetryCount()).thenReturn(3);

        /*Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.mock(Party.class),bookerId))
                .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));*/
        SimpleParty bookerParty = SimpleParty.builder()
                .partyRole(Booker)
                .partyId(bookerId)
                .partyName1(bookerId)
                .build();
        when(partyLocator.resolveParty(Mockito.any(Party.class),Mockito.eq(INTTRA_ALIAS_OWNER)))
                .thenReturn(bookerParty);

        Contract prior = getContract(BookingState.DECLINE, bookerParty, carrier, requestor, inttraReferenceNumber);
        BookingDetail detail = new BookingDetail(bookingId, inttraReferenceNumber, prior, expiresOn);
        detail.setState(BookingState.DECLINE);
        detail.setChannel(Channel.WEB);
        detail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(detail.getPayload().getTransactionParties())
                .build());

        Contract req = getContract(BookingState.REQUEST, bookerParty, carrier, requestor, inttraReferenceNumber);
        BookingDetail reqDetail = new BookingDetail(bookingId, inttraReferenceNumber, req, expiresOn);
        reqDetail.setShipmentId("req_shipment_id");
        reqDetail.setState(BookingState.REQUEST);
        reqDetail.setChannel(Channel.WEB);
        reqDetail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(reqDetail.getPayload().getTransactionParties())
                .build());

        Contract confirm = getContract(BookingState.CONFIRM, bookerParty, carrier, requestor, inttraReferenceNumber);
        BookingDetail confDetail = new BookingDetail(bookingId, inttraReferenceNumber, confirm, expiresOn);
        confDetail.setState(BookingState.CONFIRM);
        confDetail.setChannel(Channel.WEB);
        confDetail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(confDetail.getPayload().getTransactionParties())
                .build());

        Contract amend = getContract(BookingState.AMEND, bookerParty, carrier, requestor, inttraReferenceNumber);
        BookingDetail amendDetail = new BookingDetail(bookingId, inttraReferenceNumber, amend, expiresOn);
        amendDetail.setState(BookingState.AMEND);
        amendDetail.setShipmentId("amend_shipment_id");
        amendDetail.setChannel(Channel.WEB);
        amendDetail.setEnrichedAttributes(EnrichedAttributes.builder()
                .transactionPartyList(amendDetail.getPayload().getTransactionParties())
                .build());
        List<BookingDetail> bookingDetails = new ArrayList<>();
        bookingDetails.add(reqDetail);
        bookingDetails.add(confDetail);
        bookingDetails.add(amendDetail);
        bookingDetails.add(detail);
        Booking booking = new Booking(bookingDetails);

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
                .thenReturn(booking);
        when(bookingLocator.findByInttraReferenceNumber(eq(inttraReferenceNumber))).thenReturn(booking);

        when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        when(partyLocator.resolveCarrier(input.getCarrier())).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        when(partyLocator.resolveCarrier(input.getCarrier(), bookerId)).thenReturn(carrier);
        when(partyLocator.resolveParty(SimpleParty.builder()
                .partyRole(PartyRole.Requestor)
                .partyId(requestorId.toString())
                .build(), null)).thenReturn(requestor);
        when(partyLocator.resolveParty(any(),any(),any())).thenReturn(booker);

        Geography geo = mock(Geography.class);
        Country country = mock(Country.class);


        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        LocationEnrichment locationEnrichment = mock(LocationEnrichment.class);
        when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId), eq(carrierId), eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input)))
                .thenReturn(booking);

        doCallRealMethod().when(bookingReinstatementService).validateReinstatement(any(),any(),any(),any());
        BookingDetail dummyActiveDetail = new BookingDetail("test","1542442",getContract(BookingState.DECLINE, bookerParty, carrier, requestor, inttraReferenceNumber),expiresOn);
        dummyActiveDetail.setState(BookingState.AMEND);
        when(bookingLocator.findByBookerIdAndShipmentId(any(),Mockito.eq("amend_shipment_id"))).
                thenReturn(Collections.singletonList(new Booking(dummyActiveDetail)));

        input.setChannel(Channel.WEB);

        try {
            BookingResult res = bookingService.confirm(actor, input, null);
        }catch(BookingValidationException e){
            Assert.assertTrue(e.getErrors().size()==1);
            Assert.assertTrue(e.getErrors().get(0).getCode().equalsIgnoreCase("221104"));
            Assert.assertTrue(e.getErrors().get(0).getMessage().equalsIgnoreCase("Latest Customer Shipment ID amend_shipment_id associated with the booking being reinstated is invalid. It must be unique among all active bookings."));
        }
    }

    @Test
    public void testRequest() throws Exception {

        User actor = mock(User.class);
        BookingRequestContract request = TestSupport.getJsonResource("request.json", BookingRequestContract.class);
        request.setSpotRateId("123");
        request.setValueAddedServiceOffers(List.of(ValueAddedServiceOffer.builder()
                .carrierUniqueResponseId("123")
                .chargeCode("CD001")
                .containerDescription("20DC")
                .containerIsoCode("20DC")
                .productName("PD001")
                .variantName("VN001")
                .variantDescription("VD001")
                .totalAmount(100D)
                .subscriptionMode("One-Time")
                .quantity(5)
                .currencyCode("USD")
                .build()));

        request.getReferences().add( BRReference.builder().referenceType(BRReferenceType.ContractNumber).referenceValue("TE4ST").build());
        when(partyLocator.resolveParty(any(),any())).thenReturn(TestSupport.getJsonResource("booker.json", TransactionParty.class));
        when(partyLocator.resolveCarrier(any(),any())).thenReturn(TestSupport.getJsonResource("carrier.json", SimpleParty.class));
        when(actor.getCompanyId()).thenReturn(123456);
        BookingResult result = bookingService.request(actor, request, null);

        Assert.assertTrue(result!=null);
        Assert.assertTrue(result.getDisposition()==BookingDisposition.APPLIED);
    }
    
    
    @Test
    public void testGetBooking() throws IOException {
        mapper = new ObjectMapper();
        SimpleModule simpleModule = new SimpleModule();
        simpleModule.addDeserializer(OffsetDateTime.class, new OffsetDateTimeTypeConverter());
        simpleModule.addDeserializer(Contract.class, new JsonDeserializer<Contract>() {
            @Override
            public Contract deserialize(JsonParser p, DeserializationContext ctxt) throws IOException, JsonProcessingException {
                return new ContractTypeConverter().unconvert(p.getText());
            }
        });
        mapper.registerModule(simpleModule);
        User actor = mock(User.class);
        BookingDetail bookingDetail = new BookingDetail();
        ConfirmPendingMessage confirmPendingMessage = TestSupport.getJsonResource("confirm.json", ConfirmPendingMessage.class);
        bookingDetail.setPayload(confirmPendingMessage);
        bookingDetail.setPayloadType(ContractEnum.ConfirmPending);
        bookingDetail.setInttraReferenceNumber(confirmPendingMessage.getInttraReference());
        bookingDetail.setState(BookingState.CONFIRM);
        Booking booking = mock(Booking.class);
        when(booking.calcAllCompanyIdsWithAccess()).thenReturn(Set.of("1000","888999"));
        when(booking.getLatestCustomerBookingDetail()).thenReturn(getBookingDetail("request_detail.json"));
        when(booking.getLatestCarrierBookingDetail()).thenReturn(getBookingDetail("request_detail.json"));
        when(actor.getCompanyId()).thenReturn(888999);
        when(bookingLocator.findByInttraReferenceNumber(any())).thenReturn(booking);
        Booking bookingRes  = bookingService.getBooking(actor,"12345");
        Assert.assertNotNull(bookingRes);
    }

    private BookingDetail getBookingDetail(String fileName) throws IOException {
        String bookingDetailStr = TestSupport.getResourceAsString(fileName);
        BookingDetail bookingDetail = mapper.readValue(bookingDetailStr, BookingDetail.class);
        return bookingDetail;
    }
}
