package com.inttra.mercury.booking.service;

import org.mockito.Mockito;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingAction;
import com.inttra.mercury.booking.model.Input;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.PartyRole;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.util.CollectionSupport;

public class BookingAuthorizerTest {

	@Test
	public void testBookingRelationshipBetweenPartiesExists() {
		
		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.bookingRelationshipExists(Mockito.anyString(), Mockito.anyString())).thenReturn(true);
		
		testBookingRelationshipBetweenParties(platformService);

	}
	
	@Test(expectedExceptions = SecurityException.class, expectedExceptionsMessageRegExp="'.* is not setup to submit bookings to .*")
	public void testBookingRelationshipBetweenPartiesDoesNotExist() {

		PlatformService platformService = Mockito.mock(PlatformService.class);
		
		testBookingRelationshipBetweenParties(platformService);
		
	}
	
	private void testBookingRelationshipBetweenParties(PlatformService platformService) {
		
		Party carrier = new Party(PartyRole.CARRIER, "888999", "Beluga Ocean Logistics");
		Party submitter = new Party(PartyRole.FORWARDER, "999999", "Cormorant Inc.");

		ValidationContext context = Mockito.mock(ValidationContext.class);
		Mockito.when(context.getCarrier()).thenReturn(carrier);
		Mockito.when(context.getSubmitter()).thenReturn(submitter);
		
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getAction()).thenReturn(BookingAction.REQUEST);
		
		BookingAuthorizer authorizer = new BookingAuthorizer(platformService);
		
		authorizer.checkAccess(context, input);
		
		Mockito.verify(platformService).bookingRelationshipExists(carrier.getPartyId(), submitter.getPartyId());
		
		Mockito.verifyNoMoreInteractions(platformService);
		
	}
	
	private void testAction(InttraPrincipal actor, BookingAction action) {
		
		Party carrier = new Party(PartyRole.CARRIER, "888999", "Beluga Ocean Logistics");
		Party submitter = new Party(PartyRole.SUBMITTER, "999999", "Cormorant Inc.");
		Party forwarder = new Party(PartyRole.FORWARDER, "999999", "Cormorant Inc.");
		
		BookingService bookingService = Mockito.mock(BookingService.class);

		PlatformService platformService = Mockito.mock(PlatformService.class);
		Mockito.when(platformService.bookingRelationshipExists(carrier.getPartyId(), submitter.getPartyId())).thenReturn(true);
		
		Booking booking = Mockito.mock(Booking.class);
		Mockito.when(booking.calcCarrierCounterParties()).thenReturn(CollectionSupport.set(new Party(PartyRole.SUBMITTER, "999999", "Cormorant Inc.")));

		ValidationContext context = new ValidationContext(bookingService, actor, booking, CollectionSupport.set(carrier, submitter, forwarder));
		
		Input input = Mockito.mock(Input.class);
		Mockito.when(input.getAction()).thenReturn(action);

		BookingAuthorizer authorizer = new BookingAuthorizer(platformService);
		
		authorizer.checkAccess(context, input);

	}
	
	@Test(expectedExceptions = SecurityException.class, expectedExceptionsMessageRegExp = ".* is not authorized to amend this booking\\.")
	public void testAmendNotCounterParty() {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(800000);
		
		testAction(actor, BookingAction.AMEND);
	}
	
	@Test
	public void testAmendCounterParty() {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(999999);
		
		testAction(actor, BookingAction.AMEND);
	}
	
	@Test(expectedExceptions = SecurityException.class, expectedExceptionsMessageRegExp = ".* is not authorized to cancel this booking\\.")
	public void testCancelNotCounterParty() {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(800000);
		
		testAction(actor, BookingAction.CANCEL);
	}
	
	@Test
	public void testCancelCounterParty() {
		
		InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
		Mockito.when(actor.getCompanyId()).thenReturn(999999);
		
		testAction(actor, BookingAction.CANCEL);
	}


}
