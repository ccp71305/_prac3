package com.inttra.mercury.booking.service;

import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Booker;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Carrier;
import static com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole.Requestor;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.CancelMessage;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationError;
import com.inttra.mercury.booking.validation.ValidationPlan;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.util.CollectionSupport;

public class BookingServiceTest {

    public static final String INTTRA_ALIAS_OWNER = "1000";

    BookingService newBookingServiceWithMocks() {

        PlatformService platformService = Mockito.mock(PlatformService.class);
        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        PartyLocator partyLocator = Mockito.mock(PartyLocator.class);
        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
        ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class,Mockito.RETURNS_DEEP_STUBS);
        BookingAuthorizer authorizer = Mockito.mock(BookingAuthorizer.class);
        GeographyService geographyService = Mockito.mock(GeographyService.class);
        BookingService bookingService =
            new BookingService(
                platformService,
                bookingDetailDao,
                partyLocator,
                bookingLocator,
                relay,
                validationPlanFactory,
                authorizer,
                geographyService);

        return bookingService;
    }

    @Test(expectedExceptions = NullPointerException.class)
    public void testHandleNoAction() throws Exception {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        BookingRequestContract input = new BookingRequestContract();
        BookingService bookingService = newBookingServiceWithMocks();
        bookingService.request(actor, input);
    }

    @Test
    public void testCreateFromConfirm() throws Exception {
        testCreate(Carrier, BookingState.CONFIRM);
    }
    
    @Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "Must specify channel.*")
    public void testCreateFromConfirmNoChannel() throws Exception {
    	
        User actor = Mockito.mock(User.class);

        BookingConfirmContract confirm = Mockito.mock(BookingConfirmContract.class);
        Mockito.when(confirm.getBookingStateValue()).thenReturn(BookingState.CONFIRM);
        
        BookingService bookingService = newBookingServiceWithMocks();
        Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.any(), Mockito.any())).thenReturn(new SimpleParty());

        bookingService.confirm(actor, confirm, null);
    }


    @Test
    public void testCreateFromRequest() throws Exception {
        testCreate(PartyRole.Carrier_CounterParty, BookingState.REQUEST);
    }

    @Test(expectedExceptions = IllegalArgumentException.class, expectedExceptionsMessageRegExp = "Must specify channel.*")
    public void testCreateFromRequestNoChannel() throws Exception {
    	
        User actor = Mockito.mock(User.class);

        BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
        Mockito.when(request.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingService bookingService = newBookingServiceWithMocks();
        Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.any(), Mockito.any())).thenReturn(new SimpleParty());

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
                ? Mockito.mock(BookingConfirmContract.class)
                : Mockito.mock(BookingRequestContract.class);

        if(expectedState == BookingState.CANCEL){
            input = Mockito.mock(BookingRequestContract.class);
        }

        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(input.getBookingStateValue()).thenReturn(expectedState);
        Mockito.when(actor.getCompanyId()).thenReturn(requestorId);

        BookingService bookingService = newBookingServiceWithMocks();
        SimpleParty booker  = new SimpleParty(Booker,bookerId,"Booker");
        SimpleParty carrier  = new SimpleParty(Carrier,carrierId,"carrier");
        SimpleParty requestor = new SimpleParty(Requestor,requestorId.toString(),"Requestor");

        Mockito.when(input.getBooker()).thenReturn(booker);
        Mockito.when(input.getCarrier()).thenReturn(carrier);
        PartyLocator partyLocator = Mockito.mock(PartyLocator.class);
        bookingService.setPartyLocator(partyLocator);
        Mockito.when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),bookerId)).thenReturn(carrier);
        Mockito.when(
            partyLocator.resolveParty(
                (new SimpleParty(PartyRole.Requestor,
                    String.valueOf(requestorId.toString()),
                    null,
                    null)),
                null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        Mockito.when(bookingService.getBookingDetailDao().save(Mockito.any(BookingDetail.class)))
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
        
        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country);
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        bookingService.setLocationEnrichment(locationEnrichment);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        ValidationContext context = bookingService.buildValidationContext(actor, input);

        BookingResult res =
            bookingService.create(
                input,
                context,
                expectedState == BookingState.REQUEST ? BookingState.REQUEST : BookingState.CONFIRM,
                BookingService.calcDefaultChannel(actor));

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

        Mockito.verify(bookingService.getBookingLocator()).getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input));
        Mockito.verify(bookingService.getBookingDetailDao())
            .save(Mockito.eq(res.getBookingDetails().get(0)));
        Mockito.verify(bookingService.getBookingEventRelay())
            .bookingWasCreated(
                Mockito.eq(res.getBooking()), Mockito.eq(res.getBookingDetails().get(0)));
        Mockito.verifyNoMoreInteractions(
            bookingService.getBookingLocator(),
            bookingService.getBookingDetailDao(),
            bookingService.getBookingEventRelay());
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

        input = state.isCarrierStatus() ? Mockito.mock(BookingConfirmContract.class): Mockito.mock(BookingRequestContract.class);

        if(state == BookingState.CANCEL){
            input = Mockito.mock(CancelMessage.class);
        }

        Mockito.when(input.getBookingStateValue()).thenReturn(state);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(actor.getCompanyId()).thenReturn(requestorId);
        BookingService bookingService = newBookingServiceWithMocks();

        Mockito.when(bookingService
            .getBookingLocator()
            .getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
            .thenReturn(booking);
        SimpleParty booker  = new SimpleParty(Booker,bookerId,"Booker");
        SimpleParty carrier  = new SimpleParty(Carrier,carrierId,"carrier");
        SimpleParty requestor = new SimpleParty(Requestor,requestorId.toString(),"Requestor");
        Mockito.when(input.getBooker()).thenReturn(booker);
        Mockito.when(input.getCarrier()).thenReturn(carrier);
        PartyLocator partyLocator = Mockito.mock(PartyLocator.class);
        bookingService.setPartyLocator(partyLocator);
        Mockito.when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),bookerId)).thenReturn(carrier);
        Mockito.when(
            partyLocator.resolveParty(
                (new SimpleParty(PartyRole.Requestor,
                    String.valueOf(requestorId.toString()),
                    null,
                    null)),
                null)).thenReturn(requestor);

        Geography geo = Mockito.mock(Geography.class);
        Country country = Mockito.mock(Country.class);
        
        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country);
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        bookingService.setLocationEnrichment(locationEnrichment);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        ValidationContext context = bookingService.buildValidationContext(actor,input);
        ValidationPlan plan = bookingService.getValidationPlanFactory().newValidationPlan(input,context);
        List<ValidationError> errorList = new ArrayList<ValidationError>();
        Mockito.when(plan.apply(Mockito.any(BookingRequestContract.class),Mockito.any(ValidationContext.class))).thenReturn(errorList);

        BookingResult res = null;
        switch (state) {
            case PENDING:
                res = bookingService.pending(actor,(BookingConfirmContract)input);
                break;
            case DECLINE:
                res = bookingService.decline(actor,(BookingConfirmContract)input);
                break;
            case REPLACE:
                res = bookingService.replace(actor,(BookingConfirmContract)input);
                break;
            case CANCEL:
                res = bookingService.cancel(actor,(CancelMessage) input);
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

    @SuppressWarnings("incomplete-switch")
    void testUpdate(BookingState currentState, BookingState expectedState) throws Exception {

        BookingService bookingService = newBookingServiceWithMocks();

        Contract input;

        OffsetDateTime now = OffsetDateTime.now();

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);


        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Integer requestorId = TestSupport.getRandomNumber();
        Date expiresOn = BookingService.calcExpiresOn(now);

        // XXX not correct -- the input needs to track to the proposed state
        input =
            expectedState.isCarrierStatus()
                ? Mockito.mock(BookingConfirmContract.class)
                : Mockito.mock(BookingRequestContract.class);

        if(expectedState == BookingState.CANCEL){
            input = Mockito.mock(CancelMessage.class);
        }

        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(input.getBookingStateValue()).thenReturn(expectedState);
        Mockito.when(actor.getCompanyId()).thenReturn(requestorId);

        Mockito.when(bookingService.getBookingDetailDao().save(Mockito.any(BookingDetail.class)))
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
        Mockito.when(bookingService.getPartyLocator().resolveParty(Mockito.mock(Party.class),INTTRA_ALIAS_OWNER))
                .thenReturn(new SimpleParty(Booker, bookerId, bookerId));


        BookingDetail detail = new BookingDetail(bookingId, input, expiresOn);
        detail.setState(currentState);
        detail.setChannel(Channel.WEB);
        Booking booking = new Booking(detail);

        BookingLocator bookingLocator = bookingService.getBookingLocator();
        Mockito.when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
            .thenReturn(booking);

        SimpleParty booker  = new SimpleParty(Booker,bookerId,"Booker");
        SimpleParty carrier  = new SimpleParty(Carrier,carrierId,"carrier");
        SimpleParty requestor = new SimpleParty(Requestor,requestorId.toString(),"Requestor");
        Mockito.when(input.getBooker()).thenReturn(booker);
        Mockito.when(input.getCarrier()).thenReturn(carrier);
        PartyLocator partyLocator = Mockito.mock(PartyLocator.class);
        bookingService.setPartyLocator(partyLocator);
        Mockito.when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),bookerId)).thenReturn(carrier);
        Mockito.when(
            partyLocator.resolveParty(
                (new SimpleParty(PartyRole.Requestor,
                    String.valueOf(requestorId.toString()),
                    null,
                    null)),
                null)).thenReturn(requestor);

        Geography geo = Mockito.mock(Geography.class);
        Country country = Mockito.mock(Country.class);
        
        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country);
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        bookingService.setLocationEnrichment(locationEnrichment);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1));

        ValidationContext context = bookingService.buildValidationContext(actor,input);
        ValidationPlan plan = bookingService.getValidationPlanFactory().newValidationPlan(input,context);
        List<ValidationError> errorList = new ArrayList<ValidationError>();
        Mockito.when(plan.apply(Mockito.any(BookingRequestContract.class),Mockito.any(ValidationContext.class))).thenReturn(errorList);

        BookingResult res = null;
        switch (expectedState) {
            case CONFIRM:
                res = bookingService.confirm(actor,(BookingConfirmContract) input);
                break;
            case PENDING:
                res = bookingService.pending(actor,(BookingConfirmContract) input);
                break;
            case DECLINE:
                res = bookingService.decline(actor,(BookingConfirmContract) input);
                break;
            case REPLACE:
                res = bookingService.replace(actor,(BookingConfirmContract) input);
                break;
            case AMEND:
                res = bookingService.amend(actor,(BookingRequestContract) input);
                break;
            case CANCEL:
                res = bookingService.cancel(actor,(CancelMessage) input);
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

        Mockito.verify(bookingService.getBookingLocator(),Mockito.times(2))
            .getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input));
        Mockito.verify(bookingService.getBookingDetailDao())
            .save(Mockito.eq(res.getBookingDetails().get(res.getBookingDetails().size() - 1)));
        Mockito.verify(bookingService.getBookingEventRelay())
            .bookingWasUpdated(
                Mockito.eq(res.getBooking()), Mockito.eq(res.getBookingDetails().get(last)));
        Mockito.verifyNoMoreInteractions(
            bookingService.getBookingDetailDao(),
            bookingService.getBookingEventRelay());
    }

    public ValidationContext getContext(BookingState expectedState,LocationType locationType,Integer locationId) throws Exception {


        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId =
                expectedState.isCarrierStatus() ? carrierId : TestSupport.genRandomString("SHIPPER_");

        Integer requestorId = TestSupport.getRandomNumber();

        // XXX not correct -- the input needs to track to the proposed state
        Contract input =
                expectedState.isCarrierStatus()
                        ? Mockito.mock(BookingConfirmContract.class)
                        : Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(input.getBookingStateValue()).thenReturn(expectedState);
        Mockito.when(actor.getCompanyId()).thenReturn(requestorId);

        BookingService bookingService = newBookingServiceWithMocks();
        SimpleParty booker  = new SimpleParty(Booker,bookerId,"Booker");
        SimpleParty carrier  = new SimpleParty(Carrier,carrierId,"carrier");
        SimpleParty requestor = new SimpleParty(Requestor,requestorId.toString(),"Requestor");

        Mockito.when(input.getBooker()).thenReturn(booker);
        Mockito.when(input.getCarrier()).thenReturn(carrier);
        PartyLocator partyLocator = Mockito.mock(PartyLocator.class);
        bookingService.setPartyLocator(partyLocator);
        Mockito.when(partyLocator.resolveParty(input.getBooker(),INTTRA_ALIAS_OWNER)).thenReturn(booker);
        Mockito.when(partyLocator.resolveParty(input.getCarrier(),bookerId)).thenReturn(carrier);
        Mockito.when(
            partyLocator.resolveParty(
                (new SimpleParty(PartyRole.Requestor,
                    String.valueOf(requestorId.toString()),
                    null,
                    null)),
                null)).thenReturn(requestor);

        // emulate the behavior of dynamo by generating an ID and a version number

        Mockito.when(bookingService.getBookingDetailDao().save(Mockito.any(BookingDetail.class)))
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
        Country country = Mockito.mock(Country.class);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(locationType, geography, country);
        LocationAdditionalInfo tranLocation2 = new LocationAdditionalInfo(LocationType.PlaceOfReceipt, geography, country);
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        bookingService.setLocationEnrichment(locationEnrichment);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input),Mockito.eq(bookerId))).thenReturn(CollectionSupport.list(tranLocation1,tranLocation2));
        ValidationContext context = bookingService.buildValidationContext(actor, input);

        return context;
    }
    
}
