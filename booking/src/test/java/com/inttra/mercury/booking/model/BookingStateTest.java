package com.inttra.mercury.booking.model;

import java.util.Optional;
import java.util.Set;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.exceptions.BookingStateTransitionException;
import com.inttra.mercury.util.CollectionSupport;

public class BookingStateTest {

	@Test
	public void testCounterPartyAmend() throws Exception {
		
		// shipper may amend a request in the confirmed or pending state only

		for (BookingState from : CollectionSupport.list(BookingState.CONFIRMED, BookingState.PENDING)) {
			Assert.assertEquals(BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER_COUNTERPARTY, BookingAction.AMEND), Optional.of(BookingState.AMENDED));
		}

		// but not in any other state
		
		Set<BookingState> notAllowed = CollectionSupport.set(BookingState.values());
		notAllowed.removeAll(CollectionSupport.set(BookingState.CONFIRMED, BookingState.PENDING));
		for (BookingState from : notAllowed) {
			try {
				BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER_COUNTERPARTY, BookingAction.AMEND);
				Assert.fail(String.format("Expected transition failure %s"));
			}
			catch (BookingStateTransitionException e) {
				String messageTemplate = e.getMessageTemplate();
				Assert.assertNotNull(messageTemplate);
				Assert.assertEquals(messageTemplate, BookingState.MESSAGES.getString("calcTransition.AMEND").get());
			}
		}
		
		
	}
	
	@Test
	public void testCounterPartyCancel() throws Exception {

		// shipper can cancel from any active state
		
		for (BookingState from : BookingState.ACTIVE) {
			Assert.assertEquals(BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL), Optional.of(BookingState.CANCELLED));
		}

		// shipper can cancel from any inactive state, but the state will not be changed (i.e. ignore)

		for (BookingState from : BookingState.INACTIVE) {
			Assert.assertEquals(BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER_COUNTERPARTY, BookingAction.CANCEL), Optional.of(from));
		}
		
	}
	
	@Test
	public void testCounterPartyOther() throws Exception {
		
		// the only events a shipper may initiate are request, cancel and amend, regardless of state
		
		Set<BookingAction> notAllowed = CollectionSupport.set(BookingAction.values());
		notAllowed.removeAll(CollectionSupport.set(BookingAction.REQUEST, BookingAction.CANCEL, BookingAction.AMEND));
		
		for (BookingAction action : notAllowed) {
			for (BookingState from : BookingState.values()) {
				try {
					BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER_COUNTERPARTY, action);
					Assert.fail(String.format("Expected transition failure for %s on %s", action, from));
				}
				catch (BookingStateTransitionException e) {
					String messageTemplate = e.getMessageTemplate();
					Assert.assertNotNull(messageTemplate);
					Assert.assertEquals(messageTemplate, BookingState.MESSAGES.getString("calcTransition.default").get());
				}
			}
		}

	}
	
	@Test
	public void testCarrierDecline() throws Exception {
		
		// carrier can decline from any active state
		
		for (BookingState from : BookingState.ACTIVE) {
			Assert.assertEquals(BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.DECLINE), Optional.of(BookingState.DECLINED));
		}
		
		// carrier may decline from cancelled or declined, but the state will not be changed (i.e. ignore)
		
		for (BookingState from : CollectionSupport.set(BookingState.CANCELLED, BookingState.DECLINED)) {
			Assert.assertEquals(BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.DECLINE), Optional.of(from));
		}
		
		// carrier may not decline from replaced

		try {
			BookingState.calcTransition(Optional.of(BookingState.REPLACED), PartyRole.CARRIER, BookingAction.DECLINE);
			Assert.fail(String.format("Expected transition failure for %s on %s", BookingAction.DECLINE, BookingState.REPLACED));
		}
		catch (BookingStateTransitionException e) { 
			String messageTemplate = e.getMessageTemplate();
			Assert.assertNotNull(messageTemplate);
			Assert.assertEquals(messageTemplate, BookingState.MESSAGES.getString("calcTransition.default").get());
		}

	}
	
	@Test
	public void testCarrierConfirm() throws Exception {

		// carrier can confirm from any active state

		for (BookingState from : BookingState.ACTIVE) {
			Assert.assertEquals(BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.CONFIRM), Optional.of(BookingState.CONFIRMED));
		}

		// carrier may not confirm from any inactive state

		for (BookingState from : BookingState.INACTIVE) {
			try {
				BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.CONFIRM);
				Assert.fail(String.format("Expected transition failure for %s on %s", BookingAction.CONFIRM, from));
			}
			catch (BookingStateTransitionException e) {
				String messageTemplate = e.getMessageTemplate();
				Assert.assertNotNull(messageTemplate);
				Assert.assertEquals(messageTemplate, BookingState.MESSAGES.getString("calcTransition.default").get());
			}
		}

	}
	
	@Test
	public void testCarrierAcknowledge() throws Exception {
		
		// carrier can acknowledge from any active state except confirmed
		
		for (BookingState from : BookingState.ACTIVE) {
			if (from == BookingState.CONFIRMED) {
				try {
					BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.ACKNOWLEDGE);
					Assert.fail(String.format("Expected transition failure for %s on %s", BookingAction.ACKNOWLEDGE, from));
				}
				catch (BookingStateTransitionException e) {
					String messageTemplate = e.getMessageTemplate();
					Assert.assertNotNull(messageTemplate);
					Assert.assertEquals(messageTemplate, BookingState.MESSAGES.getString("calcTransition.default").get());
				}
			}
			else {
				Assert.assertEquals(BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.ACKNOWLEDGE), Optional.of(BookingState.PENDING));
			}
		}
		
		// carrier may not acknowledge from any inactive state
		
		for (BookingState from : BookingState.INACTIVE) {
			try {
				BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.ACKNOWLEDGE);
				Assert.fail(String.format("Expected transition failure for %s on %s", BookingAction.ACKNOWLEDGE, from));
			}
			catch (BookingStateTransitionException e) {
				String messageTemplate = e.getMessageTemplate();
				Assert.assertNotNull(messageTemplate);
				Assert.assertEquals(messageTemplate, BookingState.MESSAGES.getString("calcTransition.default").get());
			}
		}

	}
	
	@Test
	public void testCarrierReplace() throws Exception {

		// carrier can replace from any active state
		
		for (BookingState from : BookingState.ACTIVE) {
			Assert.assertEquals(BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.REPLACE), Optional.of(BookingState.REPLACED));
		}
		
		// carrier may not replace from any inactive state

		for (BookingState from : BookingState.INACTIVE) {
			try {
				BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, BookingAction.REPLACE);
			}
			catch (BookingStateTransitionException e) {
				String messageTemplate = e.getMessageTemplate();
				Assert.assertNotNull(messageTemplate);
				Assert.assertEquals(messageTemplate, BookingState.MESSAGES.getString("calcTransition.default").get());
			}
		}

	}
	
	@Test
	public void testCarrierOther() throws Exception {
		
		// the only events a carrier may initiate are acknowledge, decline, confirm and replace, regardless of state
		
		Set<BookingAction> notAllowed = CollectionSupport.set(BookingAction.values());
		notAllowed.removeAll(CollectionSupport.set(BookingAction.ACKNOWLEDGE, BookingAction.DECLINE, BookingAction.CONFIRM, BookingAction.REPLACE));
		for (BookingAction action : notAllowed) {
			for (BookingState from : BookingState.values()) {
				try {
					BookingState.calcTransition(Optional.of(from), PartyRole.CARRIER, action);
					Assert.fail();
				}
				catch (BookingStateTransitionException e) {
					String messageTemplate = e.getMessageTemplate();
					Assert.assertNotNull(messageTemplate);
				}
			}
		}

	}

}