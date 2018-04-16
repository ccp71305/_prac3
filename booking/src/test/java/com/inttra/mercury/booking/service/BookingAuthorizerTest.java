package com.inttra.mercury.booking.service;

import java.util.List;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.TestSupport;
import com.inttra.mercury.booking.exceptions.AuthorizationException;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.Party;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.LocationAdditionalInfo;
import com.inttra.mercury.booking.model.INTTRACommon.Artifacts.SimpleParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.LocationType;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.geography.model.Country;
import com.inttra.mercury.booking.networkservices.geography.model.Geography;
import com.inttra.mercury.booking.validation.ValidationContext;
import com.inttra.mercury.util.CollectionSupport;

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
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = "'.* is not setup to submit bookings to .*"
    )
    public void testBookingRelationshipBetweenPartiesDoesNotExist() {

        PlatformService platformService = Mockito.mock(PlatformService.class);

        testBookingRelationshipBetweenParties(platformService);
    }

    private void testBookingRelationshipBetweenParties(PlatformService platformService) {

        Party carrier = SimpleParty.builder()
        		.partyRole(PartyRole.Carrier)
        		.partyId("888999")
        		.partyName("Beluga Ocean Logistics")
        		.build();
        Party booker = SimpleParty.builder()
        		.partyRole(PartyRole.Forwarder)
        		.partyId("999999")
        		.partyName("Cormorant Inc.")
        		.build();

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        
        ValidationContext context = Mockito.mock(ValidationContext.class);
        Mockito.when(context.getCarrier()).thenReturn(carrier);
        Mockito.when(context.getBooker()).thenReturn(booker);
        Mockito.when(context.getActor()).thenReturn(actor);

        Contract contract = Mockito.mock(Contract.class);
        Mockito.when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingAuthorizer authorizer = new BookingAuthorizer(platformService);

        authorizer.checkAccess(context, contract);

        Mockito.verify(platformService)
            .bookingRelationshipExists(carrier.getPartyId(), booker.getPartyId());

        Mockito.verifyNoMoreInteractions(platformService);
    }

    private void testAction(InttraPrincipal actor, List<NetworkParticipant> actorOrgs, BookingState action) {

        Party carrier = SimpleParty.builder()
        		.partyRole(PartyRole.Carrier)
        		.partyId("888999")
        		.partyName("Beluga Ocean Logistics")
        		.build();
        Party shipper = SimpleParty.builder()
        		.partyRole(PartyRole.Shipper)
        		.partyId("999999")
        		.partyName("Cormorant Inc.")
        		.build();
        Party forwarder = SimpleParty.builder()
        		.partyRole(PartyRole.Forwarder)
        		.partyId("999994")
        		.partyName("Gannet Services (Panama City)")
        		.build();
        Party booker = SimpleParty.builder()
        		.partyRole(PartyRole.Booker)
        		.partyId("999994")
        		.partyName("Gannet Services (Panama City)")
        		.build();

        Geography geo = Mockito.mock(Geography.class);
        Country country = Mockito.mock(Country.class);
        
        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country, TestSupport.genRandomString("LOCATIONIDENTIFIER_"),null);

        BookingService bookingService = Mockito.mock(BookingService.class);

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(
            platformService.bookingRelationshipExists(carrier.getPartyId(), booker.getPartyId()))
            .thenReturn(true);
        Mockito.when(platformService.getOrganizations(Mockito.eq(actor))).thenReturn(actorOrgs);

        Booking booking = Mockito.mock(Booking.class);
        Mockito.when(booking.calcValidRequestParties())
            .thenReturn(
                CollectionSupport.set(shipper, forwarder, booker));

        ValidationContext context =
            new ValidationContext(actor, booking, CollectionSupport.set(carrier, shipper, forwarder, booker), CollectionSupport.set(tranLocation1), Channel.WEB);

        Contract input = Mockito.mock(Contract.class);
        Mockito.when(input.getBookingStateValue()).thenReturn(action);

        BookingAuthorizer authorizer = new BookingAuthorizer(platformService);

        authorizer.checkAccess(context, input);
    }

    @Test(
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = ".* is not authorized to amend this booking\\."
    )
    public void testAmendNotCounterParty() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(800000);
        Mockito.when(actor.getCompanyName()).thenReturn("Beluga Ocean Logistics");
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("800000");

        testAction(actor, CollectionSupport.list(actorOrg), BookingState.AMEND);
    }

    @Test
    public void testAmendCounterPartyShipper() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999999);

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("999999");

        testAction(actor, CollectionSupport.list(actorOrg), BookingState.AMEND);
    }

    @Test
    public void testAmendCounterPartyForwarder() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999994);

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("999994");

        testAction(actor, CollectionSupport.list(actorOrg), BookingState.AMEND);
    }

    @Test
    public void testAmendCounterPartyForwarderParent() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999997);

        NetworkParticipant actorOrgParent = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrgParent.getInttraCompanyId()).thenReturn("999997");

        NetworkParticipant actorOrgChild1 = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrgChild1.getInttraCompanyId()).thenReturn("999994");

        testAction(actor, CollectionSupport.list(actorOrgParent, actorOrgChild1), BookingState.AMEND);
    }

    @Test(
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = ".* is not authorized to cancel this booking\\."
    )
    public void testCancelNotCounterParty() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(800000);
        Mockito.when(actor.getCompanyName()).thenReturn("Beluga Ocean Logistics");

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("800000");

        testAction(actor, CollectionSupport.list(actorOrg), BookingState.CANCEL);
    }

    @Test
    public void testCancelCounterPartyShipper() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999999);
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("999999");

        testAction(actor, CollectionSupport.list(actorOrg), BookingState.CANCEL);
    }
    
    @Test
    public void testCancelCounterPartyForwarder() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999994);
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("999994");

        testAction(actor, CollectionSupport.list(actorOrg), BookingState.CANCEL);
    }

    @Test
    public void testCancelCounterPartyForwarderParent() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(999997);

        NetworkParticipant actorOrgParent = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrgParent.getInttraCompanyId()).thenReturn("999997");

        NetworkParticipant actorOrgChild1 = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrgChild1.getInttraCompanyId()).thenReturn("999994");

        testAction(actor, CollectionSupport.list(actorOrgParent, actorOrgChild1), BookingState.CANCEL);
    }

    
    private boolean testIsActorAssociatedWithCounterParty(InttraPrincipal actor, List<NetworkParticipant> actorOrgs) {

        Party carrier = SimpleParty.builder()
        		.partyRole(PartyRole.Carrier)
        		.partyId("888999")
        		.partyName("Beluga Ocean Logistics")
        		.build();
        Party shipper = SimpleParty.builder()
        		.partyRole(PartyRole.Shipper)
        		.partyId("999999")
        		.partyName("Cormorant Inc.")
        		.build();
        Party forwarder = SimpleParty.builder()
        		.partyRole(PartyRole.Forwarder)
        		.partyId("999994")
        		.partyName("Gannet Services (Panama City)")
        		.build();
        Party booker = SimpleParty.builder()
        		.partyRole(PartyRole.Booker)
        		.partyId("999994")
        		.partyName("Gannet Services (Panama City)")
        		.build();

        ValidationContext context = Mockito.mock(ValidationContext.class, Mockito.RETURNS_DEEP_STUBS);

        //TODO need to figure a better way to setup this test. Too much knowledge of the implementation.
        Mockito.when(context.getBooking().calcValidRequestParties())
                .thenReturn(CollectionSupport.set(shipper, forwarder, booker));
        Mockito.when(context.getActor()).thenReturn(actor);

        PlatformService platformService = Mockito.mock(PlatformService.class);
        Mockito.when(platformService.getOrganizations(Mockito.eq(actor))).thenReturn(actorOrgs);

        BookingAuthorizer authorizer = new BookingAuthorizer(platformService);

        return authorizer.isActorAssociatedWithCounterParty(context);
    }
    
    @Test
    public void testIsActorAssociatedWithCounterPartyShipper() {

    	InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(new Integer(999999));
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("999999");

        Assert.assertTrue(testIsActorAssociatedWithCounterParty(actor, CollectionSupport.list(actorOrg)));
    }

    @Test
    public void testIsActorAssociatedWithCounterPartyForwarder() {

    	InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(new Integer(999998));

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("999994");

        Assert.assertTrue(testIsActorAssociatedWithCounterParty(actor, CollectionSupport.list(actorOrg)));
    }
    
    @Test
    public void testIsActorAssociatedWithCounterPartyForwarderParent() {

    	InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(new Integer(999997));

        NetworkParticipant actorOrgParent = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrgParent.getInttraCompanyId()).thenReturn("999997");
        
        NetworkParticipant actorOrgChild1 = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrgParent.getInttraCompanyId()).thenReturn("999996");

        NetworkParticipant actorOrgChild2 = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrgParent.getInttraCompanyId()).thenReturn("999995");

        NetworkParticipant actorOrgChild3 = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrgParent.getInttraCompanyId()).thenReturn("999994");

        Assert.assertTrue(testIsActorAssociatedWithCounterParty(actor, CollectionSupport.list(actorOrgParent, actorOrgChild1, actorOrgChild2, actorOrgChild3)));
    }

    @Test
    public void testIsActorAssociatedWithCounterPartyCarrier() {

    	InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        Mockito.when(actor.getCompanyId()).thenReturn(new Integer(888999));

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        Mockito.when(actorOrg.getInttraCompanyId()).thenReturn("888999");

        Assert.assertFalse(testIsActorAssociatedWithCounterParty(actor, CollectionSupport.list(actorOrg)));
    }
}
