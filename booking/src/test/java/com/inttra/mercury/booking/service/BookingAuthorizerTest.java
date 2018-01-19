package com.inttra.mercury.booking.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.util.CollectionSupport;
import org.mockito.Mockito;
import org.testng.annotations.Test;

public class BookingAuthorizerTest {

    @Test
    public void testBookingRelationshipBetweenPartiesExists() {

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(
            platformService.bookingRelationshipExists(Mockito.anyString(), Mockito.anyString()))
            .thenReturn(true);

        testBookingRelationshipBetweenParties(platformService);
    }

    @Test(
        expectedExceptions = SecurityException.class,
        expectedExceptionsMessageRegExp = "'.* is not setup to submit bookings to .*"
    )
    public void testBookingRelationshipBetweenPartiesDoesNotExist() {

        PlatformService platformService = Mockito.mock(PlatformService.class);

        testBookingRelationshipBetweenParties(platformService);
    }

    private void testBookingRelationshipBetweenParties(PlatformService platformService) {

        Party carrier = new SimpleParty(PartyRole.Carrier, "888999", "Beluga Ocean Logistics");
        Party booker = new SimpleParty(PartyRole.Forwarder, "999999", "Cormorant Inc.");

        ValidationContext context = Mockito.mock(ValidationContext.class);
        Mockito.when(context.getCarrier()).thenReturn(carrier);
        Mockito.when(context.getBooker()).thenReturn(booker);

        Contract contract = Mockito.mock(Contract.class);
        Mockito.when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingAuthorizer authorizer = new BookingAuthorizer(platformService);

        authorizer.checkAccess(context, contract);

        Mockito.verify(platformService)
            .bookingRelationshipExists(carrier.getPartyId(), booker.getPartyId());

        Mockito.verifyNoMoreInteractions(platformService);
    }

    private void testAction(InttraPrincipal actor, BookingState action) {

        Party carrier = new SimpleParty(PartyRole.Carrier, "888999", "Beluga Ocean Logistics");
        Party submitter = new SimpleParty(PartyRole.Booker, "999999", "Cormorant Inc.");
        Party forwarder = new SimpleParty(PartyRole.Forwarder, "999999", "Cormorant Inc.");

        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin,12345);

        BookingService bookingService = Mockito.mock(BookingService.class);

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(
            platformService.bookingRelationshipExists(carrier.getPartyId(), submitter.getPartyId()))
            .thenReturn(true);

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcCarrierCounterParties())
            .thenReturn(
                CollectionSupport.set(new SimpleParty(PartyRole.Booker, "999999", "Cormorant Inc.")));

        ValidationContext context =
            new ValidationContext(
                bookingService, actor, booking, CollectionSupport.set(carrier, submitter, forwarder),CollectionSupport.set(tranLocation1));

        Contract input = Mockito.mock(Contract.class);
        Mockito.when(input.getBookingStateValue()).thenReturn(action);

        BookingAuthorizer authorizer = new BookingAuthorizer(platformService);

        authorizer.checkAccess(context, input);
    }

    @Test(
        expectedExceptions = SecurityException.class,
        expectedExceptionsMessageRegExp = ".* is not authorized to amend this booking\\."
    )
    public void testAmendNotCounterParty() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(800000);

        testAction(actor, BookingState.AMEND);
    }

    @Test
    public void testAmendCounterParty() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999999);

        testAction(actor, BookingState.AMEND);
    }

    @Test(
        expectedExceptions = SecurityException.class,
        expectedExceptionsMessageRegExp = ".* is not authorized to cancel this booking\\."
    )
    public void testCancelNotCounterParty() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(800000);

        testAction(actor, BookingState.CANCEL);
    }

    @Test
    public void testCancelCounterParty() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999999);

        testAction(actor, BookingState.CANCEL);
    }
}
