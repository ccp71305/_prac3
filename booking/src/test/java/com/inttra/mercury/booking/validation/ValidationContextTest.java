package com.inttra.mercury.booking.validation;

import java.util.Set;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.PartyRole;
import com.inttra.mercury.booking.service.BookingService;
import com.inttra.mercury.util.CollectionSupport;

public class ValidationContextTest {


	@Test
	public void testIsActorAssociatedWithCounterParty() {
		
		BookingService bookingService = Mockito.mock(BookingService.class);
		
		Booking booking = Mockito.mock(Booking.class);
		
		Set<Party> resolvedParties = CollectionSupport.set(new Party(PartyRole.SUBMITTER, "999999", "Cormorant Inc"),
				new Party(PartyRole.SHIPPER, "999999", "Cormorant Inc."),
				new Party(PartyRole.FORWARDER, "999998", "Fulmar Handling LTD"),
				new Party(PartyRole.SUBMITTER, "999998", "Fulmar Handling LTD"),
				new Party(PartyRole.CARRIER, "888999", "Beluga Ocean Logistics"));
		
		for (Integer partyId : CollectionSupport.list(999999, 999998)) {
			
			InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
			Mockito.when(actor.getCompanyId()).thenReturn(partyId);
			
			ValidationContext context = new ValidationContext(bookingService, actor, booking, resolvedParties);	

			Assert.assertTrue(context.isActorAssociatedWithCounterParty());
			
		}
		
		
	}
	
}
