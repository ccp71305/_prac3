package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.carrierrule.persistence.CarrierRuleDao;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.inbound.confirmation.validation.LegValidations;
import com.inttra.mercury.booking.inbound.confirmation.validation.ReferenceValidations;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.inbound.decline.DeclineMessage;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.outbound.services.OutboundService;
import com.inttra.mercury.booking.util.IdGenerator;
import com.inttra.mercury.booking.validation.BookerValidations;
import com.inttra.mercury.booking.validation.CarrierValidations;
import com.inttra.mercury.booking.validation.OptionalValidations;
import com.inttra.mercury.booking.validation.PartyValidations;
import com.inttra.mercury.booking.validation.RequestLegValidations;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.util.CollectionSupport;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.ExpectedException;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.stubbing.Answer;
import org.testng.Assert;

import javax.validation.constraints.AssertTrue;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Requestor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;

@RunWith(MockitoJUnitRunner.Silent.class)
public class BookingServiceTest {

    public static final String INTTRA_ALIAS_OWNER = "1000";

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
    private GeographyService geographyService;

    @Mock
    private LocationEnrichment locationEnrichment;

    @Mock
    private CarrierRuleDao carrierRuleDao;

    @Mock
    private CarrierValidations carrierValidations;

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
    private RequestLegValidations requestLegValidations;

    @Mock
    private ReferenceValidations confirmPendingReferenceValidations;

    @Mock
    private LegValidations confirmPendingLegValidations;

    private ValidationPlanFactory validationPlanFactory;

    private ValidationService validationService;

    private BookingService bookingService;

    private OutboundService outboundService;

    private IdGenerator idGenerator;

    @Rule
    public ExpectedException expectedEx = ExpectedException.none();

    @Before
    public void setup() {
        partyValidations = Mockito.mock(PartyValidations.class);
        validationPlanFactory = new ValidationPlanFactory(carrierValidations, bookerValidations,
                partyValidations, headerLocationValidations, confirmPendingHeaderLocationValidations,
                confirmPendingPartyValidations, optionalValidations, carrierRuleDao, requestLegValidations,
                confirmPendingReferenceValidations, confirmPendingLegValidations);
        validationService = Mockito.spy(new ValidationService(bookingLocator, locationEnrichment,
                partyLocator, bookingAuthorizer, validationPlanFactory, partyValidations));

        outboundService = Mockito.mock(OutboundService.class);
        idGenerator = new IdGenerator();
        bookingService = new BookingService(
                bookingDetailDao,
                bookingLocator,
                bookingEventRelay,
                validationService,
                outboundService,
                idGenerator);
    }

    @Test(expected = NullPointerException.class)
    public void testHandleNoAction() throws Exception {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        BookingRequestContract input = new BookingRequestContract();
        bookingService.request(actor, input, Channel.WEB);
    }

    @Test
    public void testCreateFromConfirm() throws Exception {
        testCreate(Carrier, BookingState.CONFIRM);
    }

    @Test
    public void testCreateFromConfirmNoChannel() throws Exception {
        expectedEx.expect(IllegalArgumentException.class);
        expectedEx.expectMessage("Must specify channel");

        User actor = Mockito.mock(User.class);
        ConfirmPendingMessage confirmPendingMessage = Mockito.mock(ConfirmPendingMessage.class);
        Mockito.when(confirmPendingMessage.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        Mockito.when(confirmPendingMessage.getCarrier()).thenReturn(new SimpleParty());
        Mockito.when(confirmPendingMessage.getBooker()).thenReturn(new SimpleParty());
        Mockito.when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(new SimpleParty());

        bookingService.confirm(actor, confirmPendingMessage, null);
    }


    @Test
    public void testCreateFromRequest() throws Exception {
        testCreate(PartyRole.Carrier_CounterParty, BookingState.REQUEST);
    }

    @Test
    public void testCreateFromRequestNoChannel() throws Exception {
        expectedEx.expect(Exception.class);

        User actor = Mockito.mock(User.class);
        BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
        Mockito.when(request.getCarrier()).thenReturn(new SimpleParty());
        Mockito.when(request.getBooker()).thenReturn(new SimpleParty());
        Mockito.when(request.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        Mockito.when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(new SimpleParty());

        bookingService.request(actor, request, null);
    }

    void testCreate(PartyRole role, BookingState expectedState) throws Exception {

        User actor = Mockito.mock(User.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId =
                expectedState.isCarrierStatus() ? carrierId : TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();

        // XXX not correct -- the input needs to track to the proposed state
        Contract input =
                expectedState.isCarrierStatus()
                        ? Mockito.mock(ConfirmPendingMessage.class)
                        : Mockito.mock(BookingRequestContract.class);

        if(expectedState == BookingState.CANCEL){
            input = Mockito.mock(BookingRequestContract.class);
        }

        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(input.getBookingStateValue()).thenReturn(expectedState);
        Mockito.when(actor.getCompanyId()).thenReturn(requestorId);

        SimpleParty booker  = SimpleParty.builder()
        		.partyRole(Booker)
        		.partyId(bookerId)
        		.partyName("Booker")
        		.build();
        SimpleParty carrier  = SimpleParty.builder()
        		.partyRole(Carrier)
        		.partyId(carrierId)
        		.partyName("carrier")
        		.build();
        SimpleParty requestor = SimpleParty.builder()
        		.partyRole(Requestor)
        		.partyId(requestorId.toString())
        		.partyName("Requestor")
        		.build();

        Mockito.when(input.getBooker()).thenReturn(booker);
        Mockito.when(input.getCarrier()).thenReturn(carrier);
        List parties = new ArrayList<SimpleParty>(){{
            add(booker);
            add(carrier);
        }};
        Mockito.when(input.getParties()).thenReturn(parties);
        Mockito.when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getBooker(),carrierId)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),bookerId)).thenReturn(carrier);
        Mockito.when(partyLocator.resolveParty(SimpleParty.builder()
        		.partyRole(PartyRole.Requestor)
        		.partyId(requestorId.toString())
        		.build(), null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        Mockito.when(bookingDetailDao.save(Mockito.any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {

                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });

        Geography geo = Mockito.mock(Geography.class);
        Country country = Mockito.mock(Country.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        ValidationContext context = validationService.buildValidationContext(actor, input, Channel.WEB);

        BookingResult res =
                bookingService.create(
                        input,
                        context,
                        expectedState == BookingState.REQUEST ? BookingState.REQUEST : BookingState.CONFIRM,
                        Channel.WEB);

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

        Assert.assertNotNull(res.getBookingDetails());
        Assert.assertEquals(res.getBookingDetails().size(), 1);
        Assert.assertEquals(
                res.getBookingDetails().get(0).getBookingId(), res.getBooking().getBookingId());
        Assert.assertTrue(res.getBookingDetails().get(0).getSequenceNumber().endsWith(expectedState.toString()));
        Assert.assertEquals(res.getBookingDetails().get(0).getPayload(), input);
        Assert.assertEquals(res.getBookingDetails().get(0).getVersion(), new Integer(1));
        Assert.assertNotNull(res.getBookingDetails().get(0).getAudit());
        Assert.assertNotNull(res.getBookingDetails().get(0).getExpiresOn());
        Assert.assertEquals(
                res.getBookingDetails().get(0).getExpiresOn(), res.getBooking().getExpiresOn());

        Mockito.verify(bookingLocator).getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input));
        Mockito.verify(bookingDetailDao)
                .save(Mockito.eq(res.getBookingDetails().get(0)));
        Mockito.verify(bookingEventRelay)
                .bookingWasCreated(Mockito.eq(res.getBooking()), 
                		Mockito.eq(context));
        Mockito.verifyNoMoreInteractions(bookingLocator, bookingDetailDao, bookingEventRelay);
    }

    @Test
    public void testAcknowledgeNonexistentBookingIsIgnored() throws Exception {
        testIsIgnored(BookingState.PENDING, null);
    }

    @Test
    public void testDeclineNonexistentBookingIsIgnored() throws Exception {
        testIsIgnored(BookingState.DECLINE, null);
    }

    @Test
    public void testReplaceNonexistentBookingIsIgnored() throws Exception {
        testIsIgnored(BookingState.REPLACE, null);
    }

    @SuppressWarnings("incomplete-switch")
    void testIsIgnored(BookingState state, Booking booking) throws Exception {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Contract input;

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = state.isCarrierStatus() ? carrierId : TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();

        input = state.isCarrierStatus()
            ? (state == BookingState.DECLINE ? Mockito.mock(DeclineMessage.class) : Mockito.mock(ConfirmPendingMessage.class))
            : Mockito.mock(BookingRequestContract.class);

        if(state == BookingState.CANCEL){
            input = Mockito.mock(CancelMessage.class);
        }

        Mockito.when(input.getBookingStateValue()).thenReturn(state);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(actor.getCompanyId()).thenReturn(requestorId);

        Mockito.when(bookingLocator
                .getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
                .thenReturn(booking);
        Mockito.when(bookingLocator
            .getBooking(Mockito.any(), Mockito.any(), Mockito.eq(input)))
            .thenReturn(booking);

        SimpleParty booker  = SimpleParty.builder()
        		.partyRole(Booker)
        		.partyId(bookerId)
        		.partyName("Booker")
        		.build();
        SimpleParty carrier  = SimpleParty.builder()
        		.partyRole(Carrier)
        		.partyId(carrierId)
        		.partyName("carrier")
        		.build();
        SimpleParty requestor = SimpleParty.builder()
        		.partyRole(Requestor)
        		.partyId(requestorId.toString())
        		.partyName("Requestor")
        		.build();
        Mockito.when(input.getBooker()).thenReturn(booker);
        Mockito.when(input.getCarrier()).thenReturn(carrier);
        Mockito.when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),bookerId)).thenReturn(carrier);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        Mockito.when(partyLocator.resolveParty(SimpleParty.builder()
        		.partyRole(PartyRole.Requestor)
        		.partyId(requestorId.toString())
        		.build(), null)).thenReturn(requestor);

        Geography geo = Mockito.mock(Geography.class);
        Country country = Mockito.mock(Country.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        BookingResult res = null;
        switch (state) {
            case PENDING:
                res = bookingService.pending(actor,(ConfirmPendingMessage)input, Channel.WEB);
                break;
            case DECLINE:
                res = bookingService.decline(actor,(DeclineMessage)input, Channel.WEB);
                break;
            case REPLACE:
                res = bookingService.replace(actor,(ConfirmPendingMessage)input, Channel.WEB);
                break;
            case CANCEL:
                res = bookingService.cancel(actor,(CancelMessage) input, Channel.WEB);
                break;
        }

        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(), BookingDisposition.IGNORED);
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
        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcState()).thenReturn(BookingState.CANCEL);
        Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        testIsIgnored(BookingState.DECLINE, booking);
    }

    @Test
    public void testDeclineFromDeclineIsIgnored() throws Exception {
        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcState()).thenReturn(BookingState.DECLINE);
        Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        testIsIgnored(BookingState.DECLINE, booking);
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
        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcState()).thenReturn(BookingState.CANCEL);
        Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        testIsIgnored(BookingState.CANCEL, booking);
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
        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcState()).thenReturn(BookingState.DECLINE);
        Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        testIsIgnored(BookingState.CANCEL, booking);
    }

    @Test
    public void testCancelFromReplacedIsIgnored() throws Exception {
        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcState()).thenReturn(BookingState.REPLACE);
        Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
        testIsIgnored(BookingState.CANCEL, booking);
    }

    @Test
    public void testIdGenerator() throws Exception {
        int i = 0;
        int loopTimes = 10000;
        HashMap<String, Integer> hashMap = new HashMap<>();
        // Try to insert 100K unique values into Hashmap
        while (i < loopTimes) {
            hashMap.put(idGenerator.getUniqueId(), i);
            i++;
        }
        //Assert.assertTrue(loopTimes == hashMap.size());
    System.out.println(hashMap);
    }

    @SuppressWarnings("incomplete-switch")
    void testUpdate(BookingState currentState, BookingState expectedState) throws Exception {

        Contract input;
        OffsetDateTime now = OffsetDateTime.now();

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);


        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();
        Date expiresOn = BookingService.calcExpiresOn(now);

        // XXX not correct -- the input needs to track to the proposed state

        input = expectedState.isCarrierStatus()
            ? (expectedState == BookingState.DECLINE ? Mockito.mock(DeclineMessage.class) : Mockito.mock(ConfirmPendingMessage.class))
            : Mockito.mock(BookingRequestContract.class);

        if(expectedState == BookingState.CANCEL){
            input = Mockito.mock(CancelMessage.class);
        }

        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(input.getBookingStateValue()).thenReturn(expectedState);
        Mockito.when(actor.getCompanyId()).thenReturn(requestorId);

        Mockito.when(bookingDetailDao.save(Mockito.any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {

                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });


        /*Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.mock(Party.class),bookerId))
                .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));*/
        SimpleParty bookerParty = SimpleParty.builder()
        		.partyRole(Booker)
        		.partyId(bookerId)
        		.partyName(bookerId)
        		.build();
        Mockito.when(partyLocator.resolveParty(Mockito.any(Party.class),Mockito.eq(INTTRA_ALIAS_OWNER)))
                .thenReturn(bookerParty);



        BookingDetail detail = new BookingDetail(bookingId, input, expiresOn);
        detail.setState(currentState);
        detail.setChannel(Channel.WEB);
        Booking booking = new Booking(detail);

        Mockito.when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
                .thenReturn(booking);



        SimpleParty booker  = SimpleParty.builder()
        		.partyRole(Booker)
        		.partyId(bookerId)
        		.partyName("Booker")
        		.build();
        SimpleParty carrier  = SimpleParty.builder()
        		.partyRole(Carrier)
        		.partyId(carrierId)
        		.partyName("carrier")
        		.build();
        SimpleParty requestor = SimpleParty.builder()
        		.partyRole(Requestor)
        		.partyId(requestorId.toString())
        		.partyName("Requestor")
        		.build();
        Mockito.when(input.getBooker()).thenReturn(booker);
        Mockito.when(input.getCarrier()).thenReturn(carrier);
        List parties = new ArrayList<SimpleParty>(){{
            add(booker);
            add(carrier);
        }};
        Mockito.when(input.getParties()).thenReturn(parties);
        Mockito.when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),bookerId)).thenReturn(carrier);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        Mockito.when(partyLocator.resolveParty(SimpleParty.builder()
        		.partyRole(PartyRole.Requestor)
        		.partyId(requestorId.toString())
        		.build(), null)).thenReturn(requestor);

        Geography geo = Mockito.mock(Geography.class);
        Country country = Mockito.mock(Country.class);


        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country,TestSupport.genRandomString("LOCATIONIDENTIFIER_"),TestSupport.genRandomString("COUNTRYIDENTIFIER_"));
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        Mockito.when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input)))
            .thenReturn(booking);

        BookingResult res = null;
        switch (expectedState) {
            case CONFIRM:
                res = bookingService.confirm(actor,(ConfirmPendingMessage) input, Channel.WEB);
                break;
            case PENDING:
                res = bookingService.pending(actor,(ConfirmPendingMessage) input, Channel.WEB);
                break;
            case DECLINE:
                res = bookingService.decline(actor,(DeclineMessage) input, Channel.WEB);
                break;
            case REPLACE:
                res = bookingService.replace(actor,(ConfirmPendingMessage) input, Channel.WEB);
                break;
            case AMEND:
                res = bookingService.amend(actor,(BookingRequestContract) input, Channel.WEB);
                break;
            case CANCEL:
                res = bookingService.cancel(actor,(CancelMessage) input, Channel.WEB);
                break;
        }

        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
        Assert.assertEquals(res.getBooking(), booking);
        Assert.assertEquals(res.getBooking().calcState(), expectedState);
        Assert.assertNotNull(res.getBooking().getExpiresOn());
        Assert.assertNotNull(res.getBooking().getChannel());
        Assert.assertEquals(res.getBooking().getChannel(), Channel.WEB);
        Assert.assertNotNull(res.getBookingDetails());
        Assert.assertTrue(res.getBookingDetails().size() > 0);
        int last = res.getBookingDetails().size() - 1;
        Assert.assertEquals(
                res.getBookingDetails().get(last).getBookingId(), res.getBooking().getBookingId());
        Assert.assertTrue(res.getBookingDetails().get(last).getSequenceNumber().endsWith(expectedState.toString()));
        Assert.assertEquals(res.getBookingDetails().get(last).getPayload(), input);
        Assert.assertEquals(res.getBookingDetails().get(last).getVersion(), new Integer(1));
        Assert.assertNotNull(res.getBookingDetails().get(last).getAudit());
        Assert.assertNotNull(res.getBookingDetails().get(last).getChannel());
        Assert.assertTrue(res.getBookingDetails().stream().allMatch(x -> x.getExpiresOn() != null));
        Date bExpiresOn = res.getBooking().getExpiresOn();
        Assert.assertTrue(
                res.getBookingDetails().stream().allMatch(x -> x.getExpiresOn().equals(bExpiresOn)));

        if(expectedState.isCarrierStatus()){
            Mockito.verify(bookingLocator, Mockito.times(1))
                    .getBooking(Mockito.eq(carrierId), Mockito.eq(null), Mockito.eq(input));
        }
        else {
            Mockito.verify(bookingLocator, Mockito.times(1))
                    .getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input));
        }
        Mockito.verify(bookingDetailDao)
                .save(Mockito.eq(res.getBookingDetails().get(res.getBookingDetails().size() - 1)));
        Mockito.verify(bookingEventRelay)
                .bookingWasUpdated(Mockito.eq(res.getBooking()),
                		Mockito.any(ValidationContext.class));
        Mockito.verifyNoMoreInteractions(bookingDetailDao, bookingEventRelay);
    }

    public ValidationContext getContext(BookingState expectedState,LocationType locationType,Integer locationId,String locationIdentifier,Integer countryId, String countryIdentifier) throws Exception {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId =
                expectedState.isCarrierStatus() ? carrierId : TestSupport.genRandomString("SHIPPER_");

        Integer requestorId = TestSupport.getRandomNumber();

        // XXX not correct -- the input needs to track to the proposed state
        Contract input =
                expectedState.isCarrierStatus()
                        ? Mockito.mock(ConfirmPendingMessage.class)
                        : Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(input.getBookingStateValue()).thenReturn(expectedState);
        Mockito.when(actor.getCompanyId()).thenReturn(requestorId);

        SimpleParty booker  = SimpleParty.builder()
        		.partyRole(Booker)
        		.partyId(bookerId)
        		.partyName("Booker")
        		.build();
        SimpleParty carrier  = SimpleParty.builder()
        		.partyRole(Carrier)
        		.partyId(carrierId)
        		.partyName("carrier")
        		.build();
        SimpleParty requestor = SimpleParty.builder()
        		.partyRole(Requestor)
        		.partyId(requestorId.toString())
        		.partyName("Requestor")
        		.build();

        Mockito.when(input.getBooker()).thenReturn(booker);
        Mockito.when(input.getCarrier()).thenReturn(carrier);

        bookingLocator = Mockito.mock(BookingLocator.class);
        partyLocator = Mockito.mock(PartyLocator.class);
        bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        locationEnrichment = Mockito.mock(LocationEnrichment.class);
        setup();

        Mockito.when(partyLocator.resolveParty(input.getBooker(), INTTRA_ALIAS_OWNER)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(), INTTRA_ALIAS_OWNER)).thenReturn(carrier);
        Mockito.when(partyLocator.resolveParty(input.getBooker(), carrierId)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(), bookerId)).thenReturn(carrier);

        doNothing().when(partyValidations).verifyBooker(any(), any(), any());
        doNothing().when(partyValidations).verifyCarrier(any(), any(), any());

        Mockito.when(partyLocator.resolveParty(SimpleParty.builder()
        		.partyRole(PartyRole.Requestor)
        		.partyId(requestorId.toString())
        		.build(), null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        Mockito.when(bookingDetailDao.save(Mockito.any(BookingDetail.class)))
                .thenAnswer(
                        new Answer<BookingDetail>() {

                            @Override
                            public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
                                BookingDetail detail = (BookingDetail) invocation.getArgument(0);
                                detail.setVersion(1);
                                return detail;
                            }
                        });

        Geography geography = new Geography();
        geography.setLocationId(locationId);
        Country country = new Country();
        country.setIdentifiers(new ArrayList<>());
        country.setId(countryId);
        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(locationType, geography,country,locationIdentifier,countryIdentifier);
        LocationAdditionalInfo tranLocation2 = new LocationAdditionalInfo(LocationType.PlaceOfReceipt, geography,country,locationIdentifier,countryIdentifier);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1,tranLocation2));
        return validationService.buildValidationContext(actor, input, Channel.WEB);
    }
}