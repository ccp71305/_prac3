package com.inttra.mercury.booking.service;

import com.inttra.mercury.booking.enrichment.LocationEnrichment;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.networkservices.geography.GeographyService;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.util.CollectionSupport;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.Date;

import org.junit.Ignore;
import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingConfirmContract;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;

public class BookingServiceTest {

    BookingService newBookingServiceWithMocks() {

        PlatformService platformService = Mockito.mock(PlatformService.class);
        PlatformLocationService platformLocationService = Mockito.mock(PlatformLocationService.class);
        BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
        CarrierLocator carrierLocator = Mockito.mock(CarrierLocator.class);
        BookerLocator bookerLocator = Mockito.mock(BookerLocator.class);
        BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
        BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
        ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
        BookingAuthorizer authorizer = Mockito.mock(BookingAuthorizer.class);
        GeographyService geographyService = Mockito.mock(GeographyService.class);
        BookingService bookingService =
            new BookingService(
                platformService,
                bookingDetailDao,
                carrierLocator,
                bookerLocator,
                bookingLocator,
                relay,
                validationPlanFactory,
                authorizer,
                geographyService,
                platformLocationService);

        return bookingService;
    }

    @Test
    @Ignore
    public void GenerateSample() throws IOException {
    /*
    BRReference obj = new BRReference();
    obj.setDateFormat(DateFormat.CCYYMMDD);
    obj.setExpiryDate("ASASAAS");
    obj.setIssueDate("SNDSDBS");
    obj.setReferenceType(BRReferenceType.ConsigneeReferenceNumber);

     BookingRequestContract contract = new BookingRequestContract();


     ObjectMapper mapper = new ObjectMapper();
     mapper.writeValue(new File("C:\\A\\file.json"),obj);
     String jsonInString = mapper.writeValueAsString(contract);
     System.out.println(jsonInString);
     */
    }

    @Test(expectedExceptions = NullPointerException.class)
    public void testHandleNoAction() throws Exception {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        BookingRequestContract input = new BookingRequestContract();
        BookingService bookingService = newBookingServiceWithMocks();
        bookingService.handle(actor, input);
    }

    @Test
    public void testCreateFromConfirm() throws Exception {
        testCreate(PartyRole.Carrier, BookingState.CONFIRM);
    }

    @Test
    public void testCreateFromRequest() throws Exception {
        testCreate(PartyRole.Carrier_CounterParty, BookingState.REQUEST);
    }

    void testCreate(PartyRole role, BookingState expectedState) throws Exception {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId =
            expectedState.isCarrierStatus() ? carrierId : TestSupport.genRandomString("SHIPPER_");

        // XXX not correct -- the input needs to track to the proposed state
        Contract input =
            expectedState.isCarrierStatus()
                ? Mockito.mock(BookingConfirmContract.class)
                : Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(input.getBookingStateValue()).thenReturn(expectedState);

        BookingService bookingService = newBookingServiceWithMocks();
        Mockito.when(bookingService.getCarrierLocator().getParty(Mockito.eq(input)))
            .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));
        Mockito.when(bookingService.getBookerLocator().getParty(Mockito.eq(input)))
            .thenReturn(new SimpleParty(PartyRole.Booker, bookerId, bookerId));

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

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin,12345);
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        bookingService.setLocationEnrichment(locationEnrichment);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input))).thenReturn(CollectionSupport.list(tranLocation1));

        ValidationContext context = bookingService.buildValidationContext(actor, input);

        BookingResult res =
            bookingService.create(
                input,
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

        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = state.isCarrierStatus() ? carrierId : TestSupport.genRandomString("SHIPPER_");

        BookingRequestContract input = Mockito.mock(BookingRequestContract.class);
        Mockito.when(input.getBookingStateValue()).thenReturn(state);
        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);

        BookingService bookingService = newBookingServiceWithMocks();

        Mockito.when(bookingService
            .getBookingLocator()
            .getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
            .thenReturn(booking);
        Mockito.when(bookingService.getCarrierLocator().getParty(Mockito.eq(input)))
            .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));
        Mockito.when(bookingService.getBookerLocator().getParty(Mockito.eq(input)))
            .thenReturn(new SimpleParty(PartyRole.Booker, bookerId, bookerId));

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin,12345);
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        bookingService.setLocationEnrichment(locationEnrichment);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input))).thenReturn(CollectionSupport.list(tranLocation1));

        ValidationContext context = bookingService.buildValidationContext(actor, input);

        BookingResult res = null;
        switch (state) {
            case PENDING:
                res = bookingService.pending(input, context);
                break;
            case DECLINE:
                res = bookingService.decline(input, context);
                break;
            case REPLACE:
                res = bookingService.replace(input, context);
                break;
            case CANCEL:
                res = bookingService.cancel(input, context);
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

        OffsetDateTime now = OffsetDateTime.now();

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

        String bookingId = TestSupport.genRandomString("BOOKING_");
        String carrierId = TestSupport.genRandomString("CARRIER_");
        String bookerId = TestSupport.genRandomString("SHIPPER_");
        Date expiresOn = BookingService.calcExpiresOn(now);

        // XXX not correct -- the input needs to track to the proposed state
        Contract input =
            expectedState.isCarrierStatus()
                ? Mockito.mock(BookingConfirmContract.class)
                : Mockito.mock(BookingRequestContract.class);

        Mockito.when(input.getCarrierId()).thenReturn(carrierId);
        Mockito.when(input.getBookerId()).thenReturn(bookerId);
        Mockito.when(input.getBookingStateValue()).thenReturn(expectedState);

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

        
        Mockito.when(bookingService.getCarrierLocator().getParty(Mockito.eq(input)))
            .thenReturn(new SimpleParty(PartyRole.Carrier, carrierId, carrierId));
        Mockito.when(bookingService.getBookerLocator().getParty(Mockito.eq(input)))
            .thenReturn(new SimpleParty(PartyRole.Booker, bookerId, bookerId));

        BookingDetail detail = new BookingDetail(bookingId, input, expiresOn);
        detail.setState(currentState);
        Booking booking = new Booking(detail);

        BookingLocator bookingLocator = bookingService.getBookingLocator();
        Mockito.when(bookingLocator.getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input)))
            .thenReturn(booking);

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin,12345);
        LocationEnrichment locationEnrichment = Mockito.mock(LocationEnrichment.class);
        bookingService.setLocationEnrichment(locationEnrichment);
        Mockito.when(locationEnrichment.enrichTransactionLocation(Mockito.eq(input))).thenReturn(CollectionSupport.list(tranLocation1));
        ValidationContext context = bookingService.buildValidationContext(actor, input);

        BookingResult res = null;
        switch (expectedState) {
            case CONFIRM:
                res = bookingService.confirm(input, context);
                break;
            case PENDING:
                res = bookingService.pending(input, context);
                break;
            case DECLINE:
                res = bookingService.decline(input, context);
                break;
            case REPLACE:
                res = bookingService.replace(input, context);
                break;
            case AMEND:
                res = bookingService.amend(input, context);
                break;
            case CANCEL:
                res = bookingService.amend(input, context);
                break;
        }

        Assert.assertNotNull(res);
        Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
        Assert.assertEquals(res.getBooking(), booking);
        Assert.assertEquals(res.getBooking().calcState(), expectedState);
        Assert.assertNotNull(res.getBooking().getExpiresOn());
        Assert.assertNotNull(res.getBookingDetails());
        Assert.assertTrue(res.getBookingDetails().size() > 0);
        int last = res.getBookingDetails().size() - 1;
        Assert.assertEquals(
            res.getBookingDetails().get(last).getBookingId(), res.getBooking().getBookingId());
        Assert.assertTrue(res.getBookingDetails().get(last).getSequenceNumber().endsWith(expectedState.toString()));
        Assert.assertEquals(res.getBookingDetails().get(last).getPayload(), input);
        Assert.assertEquals(res.getBookingDetails().get(last).getVersion(), new Integer(1));
        Assert.assertNotNull(res.getBookingDetails().get(last).getAudit());
        Assert.assertTrue(res.getBookingDetails().stream().allMatch(x -> x.getExpiresOn() != null));
        Date bExpiresOn = res.getBooking().getExpiresOn();
        Assert.assertTrue(
            res.getBookingDetails().stream().allMatch(x -> x.getExpiresOn().equals(bExpiresOn)));

        Mockito.verify(bookingService.getBookingLocator()).getBooking(Mockito.eq(carrierId), Mockito.eq(bookerId), Mockito.eq(input));
        Mockito.verify(bookingService.getBookingDetailDao())
            .save(Mockito.eq(res.getBookingDetails().get(res.getBookingDetails().size() - 1)));
        Mockito.verify(bookingService.getBookingEventRelay())
            .bookingWasUpdated(
                Mockito.eq(res.getBooking()), Mockito.eq(res.getBookingDetails().get(last)));
        Mockito.verifyNoMoreInteractions(
            bookingService.getBookingLocator(),
            bookingService.getBookingDetailDao(),
            bookingService.getBookingEventRelay());
    }
}
