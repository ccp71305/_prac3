package com.inttra.mercury.booking.model;

import java.util.Optional;
import java.util.Set;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.booking.exceptions.StateTransitionException;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.outbound.model.EnrichedAttributes;
import com.inttra.mercury.util.CollectionSupport;

public class BookingStateTest {

    @Test
    public void testCancelToAmend() {
        testStateTransitionException(BookingState.CANCEL, PartyRole.Carrier_CounterParty, BookingState.AMEND);
    }

    @Test
    public void testCancelToPending() {
        testStateTransitionException(BookingState.CANCEL, PartyRole.Carrier_CounterParty, BookingState.PENDING);
    }

    @Test
    public void testCancelToPendingCarrier() {
        Assert.assertEquals(
                BookingState.calcTransition(
                        BookingState.CANCEL,
                        PartyRole.Carrier,
                        BookingState.PENDING,
                        Mockito.mock(Contract.class),
                        Mockito.mock(EnrichedAttributes.class)),
                Optional.of(BookingState.PENDING));
    }

    @Test
    public void testCancelToConfirm() {
        testStateTransitionException(BookingState.CANCEL, PartyRole.Carrier_CounterParty, BookingState.CONFIRM);
    }

    @Test
    public void testCancelToConfirmCarrier() {
        Assert.assertEquals(
                BookingState.calcTransition(
                        BookingState.CANCEL,
                        PartyRole.Carrier,
                        BookingState.CONFIRM,
                        Mockito.mock(Contract.class),
                        Mockito.mock(EnrichedAttributes.class)),
                Optional.of(BookingState.CONFIRM));
    }

    @Test
    public void testCancelToReplace() {
        testStateTransitionException(BookingState.CANCEL, PartyRole.Carrier_CounterParty, BookingState.REPLACE);
    }

    @Test
    public void testConfirmToPending() {
        testStateTransitionException(BookingState.CONFIRM, PartyRole.Carrier, BookingState.PENDING);
    }

    @Test
    public void testDeclineToPending() {
        Assert.assertEquals(
                BookingState.calcTransition(
                        BookingState.DECLINE,
                        PartyRole.Carrier,
                        BookingState.PENDING,
                        Mockito.mock(Contract.class),
                        Mockito.mock(EnrichedAttributes.class)),
                Optional.of(BookingState.PENDING));
    }

    @Test
    public void testDeclineToConfirm() {
        Assert.assertEquals(
                BookingState.calcTransition(
                        BookingState.DECLINE,
                        PartyRole.Carrier,
                        BookingState.CONFIRM,
                        Mockito.mock(Contract.class),
                        Mockito.mock(EnrichedAttributes.class)),
                Optional.of(BookingState.CONFIRM));
    }

    @Test
    public void testDeclineToReplace() {
        Assert.assertEquals(
                BookingState.calcTransition(
                        BookingState.DECLINE,
                        PartyRole.Carrier,
                        BookingState.REPLACE,
                        Mockito.mock(Contract.class),
                        Mockito.mock(EnrichedAttributes.class)),
                Optional.of(BookingState.REPLACE));
    }

    @Test
    public void testDeclineToAmend() {
        testStateTransitionException(BookingState.DECLINE, PartyRole.Carrier, BookingState.AMEND);
    }

    private void testStateTransitionException(BookingState fromState, PartyRole partyRole, BookingState toState) {
        try {
            BookingState.calcTransition(Optional.of(fromState),
                    partyRole,
                    toState,
                    Mockito.mock(Contract.class),
                    Mockito.mock(EnrichedAttributes.class));
            Assert.fail();
        } catch (StateTransitionException e) {
            Assert.assertEquals(e.getCode(), BookingState.ERROR_213001);
            Assert.assertTrue(e.getMessage().contains(fromState.getDisplayCode()));
            Assert.assertTrue(e.getMessage().contains(toState.getDisplayCode()));
        }
    }

    @Test
    public void testCounterPartyAmend() throws Exception {

        // shipper may amend a request in the confirmed or pending state only

        for (BookingState from : CollectionSupport.list(BookingState.CONFIRM, BookingState.PENDING)) {
            Assert.assertEquals(
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier_CounterParty,
                            BookingState.AMEND,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class)),
                    Optional.of(BookingState.AMEND));
        }

        // but not in any other state

        Set<BookingState> notAllowed = CollectionSupport.set(BookingState.values());
        notAllowed.removeAll(CollectionSupport.set(BookingState.CONFIRM, BookingState.PENDING));
        for (BookingState from : notAllowed) {
            try {
                BookingState.calcTransition(
                        Optional.of(from),
                        PartyRole.Carrier_CounterParty,
                        BookingState.AMEND,
                        Mockito.mock(Contract.class),
                        Mockito.mock(EnrichedAttributes.class));
                Assert.fail(String.format("Expected transition failure %s"));
            } catch (IllegalArgumentException e) {
                String message = e.getMessage();
                Assert.assertNotNull(message);
            } catch (StateTransitionException e) {
                String message = e.getMessage();
                Assert.assertNotNull(message);
            }
        }
    }

    @Test
    public void testCounterPartyCancel() throws Exception {

        // shipper can cancel from any active state

        for (BookingState from :
                CollectionSupport.set(
                        BookingState.REQUEST, BookingState.AMEND, BookingState.PENDING, BookingState.CONFIRM)) {
            Assert.assertEquals(
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier_CounterParty,
                            BookingState.CANCEL,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class)),
                    Optional.of(BookingState.CANCEL));
        }

        // shipper can cancel from any inactive state, but the state will not be changed (i.e. ignore)

        for (BookingState from : BookingState.INACTIVE) {
            try {
                Assert.assertEquals(
                        BookingState.calcTransition(
                                Optional.of(from),
                                PartyRole.Carrier_CounterParty,
                                BookingState.CANCEL,
                                Mockito.mock(Contract.class),
                                Mockito.mock(EnrichedAttributes.class)),
                        Optional.of(from));
            } catch (StateTransitionException ex) {
                String message = ex.getMessage();
                Assert.assertNotNull(message);
            }
        }
    }

    @Test
    public void testCounterPartyOther() throws Exception {

        // the only events a shipper may initiate are request, cancel and amend, regardless of state

        Set<BookingState> notAllowed = CollectionSupport.set(BookingState.values());
        notAllowed.removeAll(
                CollectionSupport.set(BookingState.REQUEST, BookingState.CANCEL, BookingState.AMEND));

        for (BookingState state : notAllowed) {
            for (BookingState from : BookingState.values()) {
                try {
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier_CounterParty,
                            state,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class));
                    Assert.fail(String.format("Expected transition failure for %s on %s", state, from));
                } catch (IllegalArgumentException e) {
                    String message = e.getMessage();
                    Assert.assertNotNull(message);
                } catch (StateTransitionException e) {
                    String message = e.getMessage();
                    Assert.assertNotNull(message);
                }
            }
        }
    }

    @Test
    public void testCarrierDecline() throws Exception {

        // carrier can decline from any active state

        for (BookingState from :
                CollectionSupport.set(
                        BookingState.REQUEST, BookingState.AMEND, BookingState.PENDING, BookingState.CONFIRM)) {
            Assert.assertEquals(
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier,
                            BookingState.DECLINE,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class)),
                    Optional.of(BookingState.DECLINE));
        }

        // carrier may decline from cancelled or declined, but the state will not be changed (i.e.
        // ignore)

        for (BookingState from : CollectionSupport.set(BookingState.CANCEL, BookingState.DECLINE)) {
            Assert.assertEquals(
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier,
                            BookingState.DECLINE,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class)),
                    Optional.of(from));
        }

        // carrier may not decline from replaced

        try {
            BookingState.calcTransition(
                    Optional.of(BookingState.REPLACE),
                    PartyRole.Carrier,
                    BookingState.DECLINE,
                    Mockito.mock(Contract.class),
                    Mockito.mock(EnrichedAttributes.class));
            Assert.fail(
                    String.format(
                            "Expected transition failure for %s on %s",
                            BookingState.DECLINE, BookingState.REPLACE));
        } catch (StateTransitionException ex) {
            String message = ex.getMessage();
            Assert.assertNotNull(message);
        } catch (IllegalArgumentException e) {
            String message = e.getMessage();
            Assert.assertNotNull(message);
        }
    }

    @Test
    public void testCarrierConfirm() throws Exception {

        // carrier can confirm from any active state

        for (BookingState from :
                CollectionSupport.set(
                        BookingState.REQUEST, BookingState.AMEND, BookingState.PENDING, BookingState.CONFIRM)) {
            Assert.assertEquals(
                    BookingState.calcTransition(Optional.of(from), PartyRole.Carrier, BookingState.CONFIRM, Mockito.mock(Contract.class), Mockito.mock(EnrichedAttributes.class)),
                    Optional.of(BookingState.CONFIRM));
        }

        // carrier may not confirm from any inactive state

        for (BookingState from : BookingState.INACTIVE) {
            try {
                if (from == BookingState.REPLACE){
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier,
                            BookingState.CONFIRM,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class));
                Assert.fail(
                        String.format("Expected transition failure for %s on %s", BookingState.CONFIRM, from));
            }
            } catch (IllegalArgumentException e) {
                String message = e.getMessage();
                Assert.assertNotNull(message);
            } catch (StateTransitionException e) {
                String message = e.getMessage();
                Assert.assertNotNull(message);
            }
        }
    }

    @Test
    public void testCarrierAcknowledge() throws Exception {

        // carrier can acknowledge from any active state except confirmed

        for (BookingState from : BookingState.ACTIVE) {
            if (from == BookingState.CONFIRM) {
                try {
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier,
                            BookingState.PENDING,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class));
                    Assert.fail(
                            String.format(
                                    "Expected transition failure for %s on %s", BookingState.PENDING, from));
                } catch (IllegalArgumentException e) {
                    String message = e.getMessage();
                    Assert.assertNotNull(message);
                } catch (StateTransitionException e) {
                    String message = e.getMessage();
                    Assert.assertNotNull(message);
                }
            } else {
                Assert.assertEquals(
                        BookingState.calcTransition(
                                Optional.of(from),
                                PartyRole.Carrier,
                                BookingState.PENDING,
                                Mockito.mock(Contract.class),
                                Mockito.mock(EnrichedAttributes.class)),
                        Optional.of(BookingState.PENDING));
            }
        }

        // carrier may not acknowledge from any inactive state

        for (BookingState from : BookingState.INACTIVE) {
            try {
                if (from == BookingState.REPLACE) {
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier,
                            BookingState.PENDING,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class));
                    Assert.fail(
                            String.format("Expected transition failure for %s on %s", BookingState.PENDING, from));
                }
            } catch (IllegalArgumentException e) {
                String message = e.getMessage();
                Assert.assertNotNull(message);
            } catch (StateTransitionException e) {
                String message = e.getMessage();
                Assert.assertNotNull(message);
            }
        }
    }

    @Test
    public void testCarrierReplace() throws Exception {

        // carrier can replace from any active state

        for (BookingState from :
                CollectionSupport.set(
                        BookingState.REQUEST, BookingState.AMEND, BookingState.PENDING, BookingState.CONFIRM)) {
            Assert.assertEquals(
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier,
                            BookingState.REPLACE,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class)),
                    Optional.of(BookingState.REPLACE));
        }

        // carrier may not replace from any inactive state

        for (BookingState from : BookingState.INACTIVE) {
            try {
                BookingState.calcTransition(
                        Optional.of(from),
                        PartyRole.Carrier,
                        BookingState.REPLACE,
                        Mockito.mock(Contract.class),
                        Mockito.mock(EnrichedAttributes.class));
            } catch (IllegalArgumentException e) {
                String message = e.getMessage();
                Assert.assertNotNull(message);
            } catch (StateTransitionException e) {
                String message = e.getMessage();
                Assert.assertNotNull(message);
            }
        }
    }

    @Test
    public void testCarrierOther() throws Exception {

        // the only events a carrier may initiate are acknowledge, decline, confirm and replace,
        // regardless of state

        Set<BookingState> notAllowed = CollectionSupport.set(BookingState.values());
        notAllowed.removeAll(
                CollectionSupport.set(
                        BookingState.PENDING,
                        BookingState.DECLINE,
                        BookingState.CONFIRM,
                        BookingState.REPLACE));
        for (BookingState state : notAllowed) {
            for (BookingState from : BookingState.values()) {
                try {
                    BookingState.calcTransition(
                            Optional.of(from),
                            PartyRole.Carrier,
                            state,
                            Mockito.mock(Contract.class),
                            Mockito.mock(EnrichedAttributes.class));
                    Assert.fail();
                } catch (IllegalArgumentException e) {
                    String message = e.getMessage();
                    Assert.assertNotNull(message);
                } catch (StateTransitionException e) {
                    String message = e.getMessage();
                    Assert.assertNotNull(message);
                }
            }
        }
    }
}
