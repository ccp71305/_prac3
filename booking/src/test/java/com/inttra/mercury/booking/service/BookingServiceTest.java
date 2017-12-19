package com.inttra.mercury.booking.service;

import java.time.OffsetDateTime;
import java.util.Date;

import org.mockito.Mockito;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.dao.BookingDao;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.PartyRole;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.booking.validation.ValidationPlanFactory;
import com.inttra.mercury.util.CollectionSupport;

public class BookingServiceTest {
	
	BookingService newBookingServiceWithMocks() {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		BookingDao bookingDao = Mockito.mock(BookingDao.class);
		BookingDetailDao bookingDetailDao = Mockito.mock(BookingDetailDao.class);
		CarrierLocator carrierLocator = Mockito.mock(CarrierLocator.class);
		SubmitterLocator submitterLocator = Mockito.mock(SubmitterLocator.class);
		BookingLocator bookingLocator = Mockito.mock(BookingLocator.class);
		BookingEventRelay relay = Mockito.mock(BookingEventRelay.class);
		ValidationPlanFactory validationPlanFactory = Mockito.mock(ValidationPlanFactory.class);
		BookingAuthorizer authorizer = Mockito.mock(BookingAuthorizer.class);
		BookingService bookingService = new BookingService(platformService, bookingDao, bookingDetailDao, carrierLocator, submitterLocator, bookingLocator, relay, validationPlanFactory, authorizer);
		
		return bookingService;

	}
	
	@Test(expectedExceptions = IllegalArgumentException.class)
	public void testHandleNoAction() throws Exception {

		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		
		Input input = new Input();
		
		BookingService bookingService = newBookingServiceWithMocks();

		bookingService.handle(actor, input);
		
	}
	
	@Test
	public void testCreateFromConfirm() throws Exception {
		testCreate(BookingAction.CONFIRM, PartyRole.CARRIER, BookingState.CONFIRMED);
	}
	
	@Test
	public void testCreateFromRequest() throws Exception {
		testCreate(BookingAction.REQUEST, PartyRole.CARRIER_COUNTERPARTY, BookingState.REQUESTED);
	}
	
	void testCreate(BookingAction action, PartyRole role, BookingState expectedState) throws Exception {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String submitterId = action.isCarrierAction() ? carrierId : TestSupport.genRandomString("SHIPPER_");
		
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getAction()).thenReturn(action);
		Mockito.when(input.getCarrierId()).thenReturn(carrierId);
		Mockito.when(input.getSubmitterId()).thenReturn(submitterId);

		BookingService bookingService = newBookingServiceWithMocks();
		Mockito.when(bookingService.getCarrierLocator().getParty(Mockito.eq(input))).thenReturn(new Party(PartyRole.CARRIER, carrierId));
		Mockito.when(bookingService.getSubmitterLocator().getParty(Mockito.eq(input))).thenReturn(new Party(PartyRole.SUBMITTER, submitterId));
		
		
		// emulate the behavior of dynamo by generating an ID and a version number
		
		Mockito.when(bookingService.getBookingDao().save(Mockito.any(Booking.class))).thenAnswer(new Answer<Booking>() {

			@Override
			public Booking answer(InvocationOnMock invocation) throws Throwable {
				Booking b = (Booking)invocation.getArgument(0);
				b.setBookingId(TestSupport.genRandomString("BOOKING_"));
				b.setVersion(1);
				return b;
			}
			
		});
		Mockito.when(bookingService.getBookingDetailDao().save(Mockito.any(BookingDetail.class))).thenAnswer(new Answer<BookingDetail>() {

			@Override
			public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
				BookingDetail detail = (BookingDetail)invocation.getArgument(0);
				detail.setVersion(1);
				return detail;
			}
			
		});
		
		ValidationContext context = bookingService.buildValidationContext(actor, input);
		
		BookingResult res = bookingService.create(input, context, action == BookingAction.REQUEST ? BookingState.REQUESTED : BookingState.CONFIRMED);
		
		Assert.assertNotNull(res);
		Assert.assertEquals(res.getDisposition(), BookingDisposition.APPLIED);
		Assert.assertNotNull(res.getBooking());
		Assert.assertNotNull(res.getBooking().getBookingId());
		Assert.assertEquals(res.getBooking().getCarrierId(), carrierId);
		Assert.assertEquals(res.getBooking().getSubmitterId(), submitterId);
		Assert.assertEquals(res.getBooking().getVersion(), new Integer(1));
		Assert.assertNotNull(res.getBooking().getAudit());
		Assert.assertEquals(res.getBooking().getState(), expectedState);
		Assert.assertNotNull(res.getBooking().getExpiresOn());

		Assert.assertNotNull(res.getBookingDetails());
		Assert.assertEquals(res.getBookingDetails().size(), 1);
		Assert.assertEquals(res.getBookingDetails().get(0).getBookingId(), res.getBooking().getBookingId());
		Assert.assertEquals(res.getBookingDetails().get(0).getSequenceNumber(), new Integer(0));
		Assert.assertEquals(res.getBookingDetails().get(0).getPayload(), input);
		Assert.assertEquals(res.getBookingDetails().get(0).getVersion(), new Integer(1));
		Assert.assertNotNull(res.getBookingDetails().get(0).getAudit());
		Assert.assertNotNull(res.getBookingDetails().get(0).getExpiresOn());
		Assert.assertEquals(res.getBookingDetails().get(0).getExpiresOn(), res.getBooking().getExpiresOn());

		Mockito.verify(input).getAction();
		Mockito.verify(bookingService.getBookingDao()).save(Mockito.eq(res.getBooking()));
		Mockito.verify(bookingService.getBookingDetailDao()).save(Mockito.eq(res.getBookingDetails().get(0)));
		Mockito.verify(bookingService.getBookingEventRelay()).bookingWasCreated(Mockito.eq(res.getBooking()), Mockito.eq(res.getBookingDetails().get(0)));
		Mockito.verifyNoMoreInteractions(bookingService.getBookingDao(), bookingService.getBookingDetailDao(), bookingService.getBookingEventRelay());
	
	}

	@Test
	public void testAcknowledgeNonexistentBookingIsIgnored() throws Exception {
		testIsIgnored(BookingAction.ACKNOWLEDGE, null);
	}
	
	@Test
	public void testDeclineNonexistentBookingIsIgnored() throws Exception {
		testIsIgnored(BookingAction.DECLINE, null);
	}
	
	@Test
	public void testReplaceNonexistentBookingIsIgnored() throws Exception {
		testIsIgnored(BookingAction.REPLACE, null);
	}
	
	@SuppressWarnings("incomplete-switch")
	void testIsIgnored(BookingAction action, Booking booking) throws Exception {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

		String carrierId = TestSupport.genRandomString("CARRIER_");
		String submitterId = action.isCarrierAction() ? carrierId : TestSupport.genRandomString("SHIPPER_");

		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getAction()).thenReturn(action);
		Mockito.when(input.getCarrierId()).thenReturn(carrierId);
		Mockito.when(input.getSubmitterId()).thenReturn(submitterId);

		BookingService bookingService = newBookingServiceWithMocks();
		
		Mockito.when(bookingService.getBookingLocator().getBooking(Mockito.eq(carrierId), Mockito.eq(submitterId), Mockito.eq(input))).thenReturn(booking);
		Mockito.when(bookingService.getCarrierLocator().getParty(Mockito.eq(input))).thenReturn(new Party(PartyRole.CARRIER, carrierId));
		Mockito.when(bookingService.getSubmitterLocator().getParty(Mockito.eq(input))).thenReturn(new Party(PartyRole.CARRIER_COUNTERPARTY, submitterId));

		ValidationContext context = bookingService.buildValidationContext(actor, input);
		
		BookingResult res = null;
		switch (action) {
		case ACKNOWLEDGE:
			res = bookingService.acknowledge(input, context);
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
		testUpdate(BookingState.REQUESTED, BookingAction.CONFIRM, BookingState.CONFIRMED);
	}

	@Test
	public void testConfirmFromAmended() throws Exception {
		testUpdate(BookingState.AMENDED, BookingAction.CONFIRM, BookingState.CONFIRMED);
	}

	@Test
	public void testConfirmFromPending() throws Exception {
		testUpdate(BookingState.PENDING, BookingAction.CONFIRM, BookingState.CONFIRMED);
	}
	
	@Test
	public void testConfirmFromConfirmed() throws Exception {
		testUpdate(BookingState.CONFIRMED, BookingAction.CONFIRM, BookingState.CONFIRMED);
	}

	@Test
	public void testAcknowledgeFromRequested() throws Exception {
		testUpdate(BookingState.REQUESTED, BookingAction.ACKNOWLEDGE, BookingState.PENDING);
	}
	
	@Test
	public void testAcknowledgeFromAmended() throws Exception {
		testUpdate(BookingState.AMENDED, BookingAction.ACKNOWLEDGE, BookingState.PENDING);
	}
	
	@Test
	public void testAcknowledgeFromPending() throws Exception {
		testUpdate(BookingState.PENDING, BookingAction.ACKNOWLEDGE, BookingState.PENDING);
	}
	
	@Test
	public void testDeclineFromRequested() throws Exception {
		testUpdate(BookingState.REQUESTED, BookingAction.DECLINE, BookingState.DECLINED);
	}

	@Test
	public void testDeclineFromAmended() throws Exception {
		testUpdate(BookingState.AMENDED, BookingAction.DECLINE, BookingState.DECLINED);
	}
	
	@Test
	public void testDeclineFromCancelledIsIgnored() throws Exception {
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.getState()).thenReturn(BookingState.CANCELLED);
		Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		testIsIgnored(BookingAction.DECLINE, booking);
	}
	
	@Test
	public void testDeclineFromDeclineIsIgnored() throws Exception {
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.getState()).thenReturn(BookingState.DECLINED);
		Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		testIsIgnored(BookingAction.DECLINE, booking);
	}
	
	@Test
	public void testDeclineFromConfirmed() throws Exception {
		testUpdate(BookingState.CONFIRMED, BookingAction.DECLINE, BookingState.DECLINED);
	}
	
	@Test
	public void testReplaceFromRequested() throws Exception {
		testUpdate(BookingState.REQUESTED, BookingAction.REPLACE, BookingState.REPLACED);
	}
	
	@Test
	public void testReplaceFromAmended() throws Exception {
		testUpdate(BookingState.AMENDED, BookingAction.REPLACE, BookingState.REPLACED);
	}
	
	@Test
	public void testReplaceFromPending() throws Exception {
		testUpdate(BookingState.PENDING, BookingAction.REPLACE, BookingState.REPLACED);
	}
	
	@Test
	public void testReplaceFromConfirmed() throws Exception {
		testUpdate(BookingState.CONFIRMED, BookingAction.REPLACE, BookingState.REPLACED);
	}
	
	@Test
	public void testAmendFromPending() throws Exception {
		testUpdate(BookingState.PENDING, BookingAction.AMEND, BookingState.AMENDED);
	}
	
	@Test
	public void testAmendFromConfirmed() throws Exception {
		testUpdate(BookingState.CONFIRMED, BookingAction.AMEND, BookingState.AMENDED);
	}
	
	@Test
	public void testCancelFromRequested() throws Exception {
		testUpdate(BookingState.REQUESTED, BookingAction.CANCEL, BookingState.CANCELLED);
	}
	
	@Test
	public void testCancelFromAmended() throws Exception {
		testUpdate(BookingState.AMENDED, BookingAction.CANCEL, BookingState.CANCELLED);
	}
	
	@Test
	public void testCancelFromCancelledIsIgnored() throws Exception {
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.getState()).thenReturn(BookingState.CANCELLED);
		Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		testIsIgnored(BookingAction.CANCEL, booking);
	}
	
	@Test
	public void testCancelFromPending() throws Exception {
		testUpdate(BookingState.PENDING, BookingAction.CANCEL, BookingState.CANCELLED);
	}
	
	@Test
	public void testCancelFromConfirmed() throws Exception {
		testUpdate(BookingState.CONFIRMED, BookingAction.CANCEL, BookingState.CANCELLED);
	}
	
	@Test
	public void testCancelFromDeclinedIsIgnored() throws Exception {
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.getState()).thenReturn(BookingState.DECLINED);
		Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		testIsIgnored(BookingAction.CANCEL, booking);
	}
	
	@Test
	public void testCancelFromReplacedIsIgnored() throws Exception {
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.getState()).thenReturn(BookingState.REPLACED);
		Mockito.when(booking.getBookingId()).thenReturn(TestSupport.genRandomString("BOOKING_"));
		testIsIgnored(BookingAction.CANCEL, booking);
	}
	
	@SuppressWarnings("incomplete-switch")
	void testUpdate(BookingState currentState, BookingAction action, BookingState expectedState) throws Exception {
		
		OffsetDateTime now = OffsetDateTime.now();
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);

		String bookingId = TestSupport.genRandomString("BOOKING_");
		String carrierId = TestSupport.genRandomString("CARRIER_");
		String submitterId = action.isCarrierAction() ? carrierId : TestSupport.genRandomString("SHIPPER_");
		
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getAction()).thenReturn(action);
		Mockito.when(input.getCarrierId()).thenReturn(carrierId);
		Mockito.when(input.getSubmitterId()).thenReturn(submitterId);

		BookingService bookingService = newBookingServiceWithMocks();

		Mockito.when(bookingService.getBookingDetailDao().save(Mockito.any(BookingDetail.class))).thenAnswer(new Answer<BookingDetail>() {

			@Override
			public BookingDetail answer(InvocationOnMock invocation) throws Throwable {
				BookingDetail detail = (BookingDetail)invocation.getArgument(0);
				detail.setVersion(1);
				return detail;
			}
			
		});
		
		Booking booking = new Booking();
		booking.setBookingId(bookingId);
		booking.setState(currentState);
		booking.setExpiresOn(BookingService.calcExpiresOn(now));

		Mockito.when(bookingService.getBookingLocator().getBooking(Mockito.eq(carrierId), Mockito.eq(submitterId), Mockito.eq(input))).thenReturn(booking);
		Mockito.when(bookingService.getBookingDetailDao().findByBookingId(bookingId)).thenReturn(CollectionSupport.mutableList(new BookingDetail(1, booking.getExpiresOn())));
		Mockito.when(bookingService.getCarrierLocator().getParty(Mockito.eq(input))).thenReturn(new Party(PartyRole.CARRIER, carrierId));
		Mockito.when(bookingService.getSubmitterLocator().getParty(Mockito.eq(input))).thenReturn(new Party(PartyRole.CARRIER_COUNTERPARTY, submitterId));

		ValidationContext context = bookingService.buildValidationContext(actor, input);
		
		BookingResult res = null;
		switch (action) {
		case CONFIRM:
			res = bookingService.confirm(input, context);
			break;
		case ACKNOWLEDGE:
			res = bookingService.acknowledge(input, context);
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
		Assert.assertEquals(res.getBooking().getState(), expectedState);
		Assert.assertNotNull(res.getBooking().getAudit());
		Assert.assertNotNull(res.getBooking().getExpiresOn());
		Assert.assertNotNull(res.getBookingDetails());
		Assert.assertTrue(res.getBookingDetails().size() > 0);
		int last = res.getBookingDetails().size() - 1;
		Assert.assertEquals(res.getBookingDetails().get(last).getBookingId(), res.getBooking().getBookingId());
		Assert.assertEquals(res.getBookingDetails().get(last).getSequenceNumber(), new Integer(last));
		Assert.assertEquals(res.getBookingDetails().get(last).getPayload(), input);
		Assert.assertEquals(res.getBookingDetails().get(last).getVersion(), new Integer(1));
		Assert.assertNotNull(res.getBookingDetails().get(last).getAudit());
		Assert.assertTrue(res.getBookingDetails().stream().allMatch(x -> x.getExpiresOn() != null));
		Date bExpiresOn = res.getBooking().getExpiresOn();
		Assert.assertTrue(res.getBookingDetails().stream().allMatch(x -> x.getExpiresOn().equals(bExpiresOn)));

		Mockito.verify(bookingService.getBookingDao()).save(Mockito.eq(booking));
		Mockito.verify(bookingService.getBookingDetailDao()).findByBookingId(Mockito.eq(bookingId));
		Mockito.verify(bookingService.getBookingDetailDao()).save(Mockito.eq(res.getBookingDetails().get(res.getBookingDetails().size() - 1)));
		Mockito.verify(bookingService.getBookingEventRelay()).bookingWasUpdated(Mockito.eq(res.getBooking()), Mockito.eq(res.getBookingDetails().get(last)));
		Mockito.verifyNoMoreInteractions(bookingService.getBookingDao(), bookingService.getBookingDetailDao(), bookingService.getBookingEventRelay());

	}
	
}
