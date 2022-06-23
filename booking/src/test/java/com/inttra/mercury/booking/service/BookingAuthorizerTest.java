package com.inttra.mercury.booking.service;

import java.util.Collections;
import java.util.List;

import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.networkservices.connections.ConnectionsService;
import com.inttra.mercury.booking.networkservices.connections.model.ConnectionType;
import com.inttra.mercury.booking.networkservices.participant.NetworkParticipantServiceImpl;
import com.inttra.mercury.booking.networkservices.participant.SubmitterPartyValidator;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;


public class BookingAuthorizerTest {

    @Test
    public void testBookingRelationshipBetweenPartiesExists() {

        ConnectionsService connectionsService = Mockito.mock(ConnectionsService.class);
        doReturn(true).when(connectionsService).verify(any(), eq(ConnectionType.CARRIER), any());

        NetworkParticipantServiceImpl service = Mockito.mock(NetworkParticipantServiceImpl.class);
        
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        doReturn(true).when(submitterPartyValidator).submitterPartyInHierarchy(any());
        doReturn(false).when(submitterPartyValidator).submitterPartyInPartnershipRelation(any());
        
        testBookingRelationshipBetweenParties(service, connectionsService, submitterPartyValidator);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }

    @Test(
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = "'.* is not setup to submit bookings to .*"
    )
    public void testBookingRelationshipBetweenPartiesDoesNotExist() {

        ConnectionsService connectionsService = Mockito.mock(ConnectionsService.class);
        NetworkParticipantServiceImpl service = Mockito.mock(NetworkParticipantServiceImpl.class);
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);

        testBookingRelationshipBetweenParties(service, connectionsService, submitterPartyValidator);
    }
    
    @Test(
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = "API Submitter party '.*' is not configured or authorized to submit a booking transaction."
    )
    public void testBookingRelationshipNoHierarchyNoPartnership() {
         
        ConnectionsService connectionsService = Mockito.mock(ConnectionsService.class);
        doReturn(true).when(connectionsService).verify(any(), eq(ConnectionType.CARRIER), any());
        
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        doReturn(false).when(submitterPartyValidator).submitterPartyInHierarchy(any());
        doReturn(false).when(submitterPartyValidator).submitterPartyInPartnershipRelation(any());
    
        NetworkParticipantServiceImpl service = Mockito.mock(NetworkParticipantServiceImpl.class);
    
        testBookingRelationshipBetweenParties(service, connectionsService, submitterPartyValidator);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(1)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }
    
    @Test
    public void testBookingRelationshipHierarchyExistsButNoPartnership() {
        
        ConnectionsService connectionsService = Mockito.mock(ConnectionsService.class);
        doReturn(true).when(connectionsService).verify(any(), eq(ConnectionType.CARRIER), any());
        
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        doReturn(true).when(submitterPartyValidator).submitterPartyInHierarchy(any());
        doReturn(false).when(submitterPartyValidator).submitterPartyInPartnershipRelation(any());
    
        NetworkParticipantServiceImpl service = Mockito.mock(NetworkParticipantServiceImpl.class);
    
        testBookingRelationshipBetweenParties(service, connectionsService, submitterPartyValidator);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);        
    }
    
    @Test
    public void testBookingRelationshipNoHierarchyButPartnershipExists() {
        
        ConnectionsService connectionsService = Mockito.mock(ConnectionsService.class);
        doReturn(true).when(connectionsService).verify(any(), eq(ConnectionType.CARRIER), any());
        
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        doReturn(false).when(submitterPartyValidator).submitterPartyInHierarchy(any());
        doReturn(true).when(submitterPartyValidator).submitterPartyInPartnershipRelation(any());
        
        NetworkParticipantServiceImpl service = Mockito.mock(NetworkParticipantServiceImpl.class);
        
        testBookingRelationshipBetweenParties(service, connectionsService, submitterPartyValidator);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(1)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }

    private void testBookingRelationshipBetweenParties(NetworkParticipantServiceImpl networkParticipantService,
                                                       ConnectionsService connectionsService,
                                                       SubmitterPartyValidator submitterPartyValidator) {

        Party carrier = SimpleParty.builder()
        		.partyRole(PartyRole.Carrier)
        		.partyId("888999")
        		.partyName1("Beluga Ocean Logistics")
        		.build();
        Party booker = SimpleParty.builder()
        		.partyRole(PartyRole.Forwarder)
        		.partyId("999999")
        		.partyName1("Cormorant Inc.")
        		.build();

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        
        ValidationContext context = Mockito.mock(ValidationContext.class);
        when(context.getCarrier()).thenReturn(carrier);
        when(context.getBooker()).thenReturn(booker);
        when(context.getActor()).thenReturn(actor);

        Contract contract = Mockito.mock(Contract.class);
        when(contract.getBookingStateValue()).thenReturn(BookingState.REQUEST);

        BookingAuthorizer authorizer = new BookingAuthorizer(networkParticipantService, connectionsService, submitterPartyValidator);

        authorizer.checkAccess(context, contract);
        
        verify(connectionsService, times(1)).verify(any(), eq(ConnectionType.CARRIER), any());

        Mockito.verifyNoMoreInteractions(connectionsService);
    }

    private void testAction(InttraPrincipal actor, SubmitterPartyValidator submitterPartyValidator, 
                            List<NetworkParticipant> actorOrgs, BookingState action) {

        TransactionParty carrier = SimpleParty.builder()
        		.partyRole(PartyRole.Carrier)
        		.partyId("888999")
        		.partyName1("Beluga Ocean Logistics")
        		.build();
        TransactionParty shipper = SimpleParty.builder()
        		.partyRole(PartyRole.Shipper)
        		.partyId("999999")
        		.partyName1("Cormorant Inc.")
        		.build();
        TransactionParty forwarder = SimpleParty.builder()
        		.partyRole(PartyRole.Forwarder)
        		.partyId("999994")
        		.partyName1("Gannet Services (Panama City)")
        		.build();
        TransactionParty booker = SimpleParty.builder()
        		.partyRole(PartyRole.Booker)
        		.partyId("999994")
        		.partyName1("Gannet Services (Panama City)")
        		.build();

        Geography geo = Mockito.mock(Geography.class);
        Country country = Mockito.mock(Country.class);
        
        LocationAdditionalInfo tranLocation1 = new LocationAdditionalInfo(LocationType.GoodsOrigin, geo, country, TestSupport.genRandomString("LOCATIONIDENTIFIER_"),null);

        ConnectionsService connectionsService = Mockito.mock(ConnectionsService.class);
        NetworkParticipantServiceImpl service = Mockito.mock(NetworkParticipantServiceImpl.class);

        doReturn(true).when(connectionsService).verify(booker.getPartyId(), ConnectionType.CARRIER, carrier.getPartyId());
        when(service.getOrganizations(Mockito.eq(actor.getCompanyId().toString()))).thenReturn(actorOrgs);

        Booking booking = Mockito.mock(Booking.class);
        doReturn(CollectionSupport.set(shipper, forwarder, booker)).when(booking).calcValidRequestParties();

        ValidationContext context =
            new ValidationContext(actor, booking, CollectionSupport.set(carrier, shipper, forwarder, booker), Collections.emptySet(),
                CollectionSupport.set(tranLocation1), Channel.WEB, Collections.emptySet(), Collections.emptySet(), service);

        Contract input = Mockito.mock(Contract.class);
        when(input.getBookingStateValue()).thenReturn(action);

        BookingAuthorizer authorizer = new BookingAuthorizer(service, connectionsService,submitterPartyValidator);

        authorizer.checkAccess(context, input);
    }

    @Test(
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = ".* is not authorized to amend this booking\\."
    )
    public void testAmendNotCounterPartyNoHierarchyNoPartnership() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(800000);
        when(actor.getCompanyName()).thenReturn("Beluga Ocean Logistics");
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("800000");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);

        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.AMEND);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(1)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }
    
    @Test
    public void testAmendNotCounterPartyHierarchyExistsNoPartnership() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(800000);
        when(actor.getCompanyName()).thenReturn("Beluga Ocean Logistics");
    
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("800000");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(true);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
    
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.AMEND);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);        
    }
    
    @Test
    public void testAmendNotCounterPartyNoHierarchyPartnershipExists() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(800000);
        when(actor.getCompanyName()).thenReturn("Beluga Ocean Logistics");
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("800000");
        
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(true);
        
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.AMEND);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(1)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }

    @Test
    public void testAmendCounterPartyShipperNoHierarchyNoPartnership() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(999999);

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("999999");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);

        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.AMEND);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }
    
    @Test
    public void testAmendCounterPartyShipperParentNoHierarchyNoPartnership() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(999997);
        
        NetworkParticipant actorOrgParent = Mockito.mock(NetworkParticipant.class);
        when(actorOrgParent.getInttraCompanyId()).thenReturn("999997");
        
        NetworkParticipant actorOrgChild1 = Mockito.mock(NetworkParticipant.class);
        when(actorOrgChild1.getInttraCompanyId()).thenReturn("999999");
        
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
        
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrgParent, actorOrgChild1), BookingState.AMEND);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }

    @Test
    public void testAmendCounterPartyForwarderNoHierarchyNoPartnership() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(999994);

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("999994");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
    
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.AMEND);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }

    @Test
    public void testAmendCounterPartyForwarderParentNoHierarchyNoPartnership() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(999997);

        NetworkParticipant actorOrgParent = Mockito.mock(NetworkParticipant.class);
        when(actorOrgParent.getInttraCompanyId()).thenReturn("999997");

        NetworkParticipant actorOrgChild1 = Mockito.mock(NetworkParticipant.class);
        when(actorOrgChild1.getInttraCompanyId()).thenReturn("999994");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
    
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrgParent, actorOrgChild1), BookingState.AMEND);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }

    @Test(
        expectedExceptions = AuthorizationException.class,
        expectedExceptionsMessageRegExp = ".* is not authorized to cancel this booking\\."
    )
    public void testCancelNotCounterPartyNoHierarchyNoPartnership() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(800000);
        when(actor.getCompanyName()).thenReturn("Beluga Ocean Logistics");

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("800000");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
    
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.CANCEL);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }
    
    @Test
    public void testCancelNotCounterPartyHierarchyExistsNoPartnership() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(800000);
        when(actor.getCompanyName()).thenReturn("Beluga Ocean Logistics");
    
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("800000");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(true);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
    
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.CANCEL);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);        
    }
    
    @Test
    public void testCancelNotCounterPartyNoHierarchyPartnershipExists() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(800000);
        when(actor.getCompanyName()).thenReturn("Beluga Ocean Logistics");
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("800000");
        
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(true);
        
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.CANCEL);
        verify(submitterPartyValidator, times(1)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(1)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);        
    }

    @Test
    public void testCancelCounterPartyShipperNoHierarchyNoPartnership() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(999999);
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("999999");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
    
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.CANCEL);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }
    
    @Test
    public void testCancelCounterPartyShipperParentNoHierarchyNoPartnership() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(999997);
        
        NetworkParticipant actorOrgParent = Mockito.mock(NetworkParticipant.class);
        when(actorOrgParent.getInttraCompanyId()).thenReturn("999997");
        
        NetworkParticipant actorOrgChild1 = Mockito.mock(NetworkParticipant.class);
        when(actorOrgChild1.getInttraCompanyId()).thenReturn("999999");
        
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
        
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrgParent, actorOrgChild1), BookingState.CANCEL);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }
    
    @Test
    public void testCancelCounterPartyForwarderNoHierarchyNoPartnership() {

        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(999994);
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("999994");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
    
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrg), BookingState.CANCEL);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }

    @Test
    public void testCancelCounterPartyForwarderParentNoHierarchyNoPartnership() {
        InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(999997);

        NetworkParticipant actorOrgParent = Mockito.mock(NetworkParticipant.class);
        when(actorOrgParent.getInttraCompanyId()).thenReturn("999997");

        NetworkParticipant actorOrgChild1 = Mockito.mock(NetworkParticipant.class);
        when(actorOrgChild1.getInttraCompanyId()).thenReturn("999994");
    
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(submitterPartyValidator.submitterPartyInHierarchy(any())).thenReturn(false);
        when(submitterPartyValidator.submitterPartyInPartnershipRelation(any())).thenReturn(false);
    
        testAction(actor, submitterPartyValidator, CollectionSupport.list(actorOrgParent, actorOrgChild1), BookingState.CANCEL);
        verify(submitterPartyValidator, times(0)).submitterPartyInHierarchy(any());
        verify(submitterPartyValidator, times(0)).submitterPartyInPartnershipRelation(any());
        verifyNoMoreInteractions(submitterPartyValidator);
    }
    
    private boolean testIsActorAssociatedWithCounterParty(InttraPrincipal actor, List<NetworkParticipant> actorOrgs) {

        Party carrier = SimpleParty.builder()
        		.partyRole(PartyRole.Carrier)
        		.partyId("888999")
        		.partyName1("Beluga Ocean Logistics")
        		.build();
        Party shipper = SimpleParty.builder()
        		.partyRole(PartyRole.Shipper)
        		.partyId("999999")
        		.partyName1("Cormorant Inc.")
        		.build();
        Party forwarder = SimpleParty.builder()
        		.partyRole(PartyRole.Forwarder)
        		.partyId("999994")
        		.partyName1("Gannet Services (Panama City)")
        		.build();
        Party booker = SimpleParty.builder()
        		.partyRole(PartyRole.Booker)
        		.partyId("999994")
        		.partyName1("Gannet Services (Panama City)")
        		.build();

        ValidationContext context = Mockito.mock(ValidationContext.class, Mockito.RETURNS_DEEP_STUBS);

        //TODO need to figure a better way to setup this test. Too much knowledge of the implementation.
        when(context.getBooking().calcValidRequestParties())
                .thenReturn(CollectionSupport.set(shipper, forwarder, booker));
        when(context.getActor()).thenReturn(actor);

        ConnectionsService connectionsService = Mockito.mock(ConnectionsService.class);
        NetworkParticipantServiceImpl service = Mockito.mock(NetworkParticipantServiceImpl.class);
        SubmitterPartyValidator submitterPartyValidator = Mockito.mock(SubmitterPartyValidator.class);
        when(service.getOrganizations(Mockito.eq(actor.getCompanyId().toString()))).thenReturn(actorOrgs);

        BookingAuthorizer authorizer = new BookingAuthorizer(service, connectionsService,submitterPartyValidator);

        return authorizer.isActorAssociatedWithCounterParty(context);
    }
    
    @Test
    public void testIsActorAssociatedWithCounterPartyShipper() {

    	InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(new Integer(999999));
        
        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("999999");

        Assert.assertTrue(testIsActorAssociatedWithCounterParty(actor, CollectionSupport.list(actorOrg)));
    }

    @Test
    public void testIsActorAssociatedWithCounterPartyForwarder() {

    	InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(new Integer(999998));

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("999994");

        Assert.assertTrue(testIsActorAssociatedWithCounterParty(actor, CollectionSupport.list(actorOrg)));
    }
    
    @Test
    public void testIsActorAssociatedWithCounterPartyForwarderParent() {

    	InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(new Integer(999997));

        NetworkParticipant actorOrgParent = Mockito.mock(NetworkParticipant.class);
        when(actorOrgParent.getInttraCompanyId()).thenReturn("999997");
        
        NetworkParticipant actorOrgChild1 = Mockito.mock(NetworkParticipant.class);
        when(actorOrgParent.getInttraCompanyId()).thenReturn("999996");

        NetworkParticipant actorOrgChild2 = Mockito.mock(NetworkParticipant.class);
        when(actorOrgParent.getInttraCompanyId()).thenReturn("999995");

        NetworkParticipant actorOrgChild3 = Mockito.mock(NetworkParticipant.class);
        when(actorOrgParent.getInttraCompanyId()).thenReturn("999994");

        Assert.assertTrue(testIsActorAssociatedWithCounterParty(actor, CollectionSupport.list(actorOrgParent, actorOrgChild1, actorOrgChild2, actorOrgChild3)));
    }

    @Test
    public void testIsActorAssociatedWithCounterPartyCarrier() {

    	InttraPrincipal actor = Mockito.mock(InttraPrincipal.class);
        when(actor.getCompanyId()).thenReturn(new Integer(888999));

        NetworkParticipant actorOrg = Mockito.mock(NetworkParticipant.class);
        when(actorOrg.getInttraCompanyId()).thenReturn("888999");

        Assert.assertFalse(testIsActorAssociatedWithCounterParty(actor, CollectionSupport.list(actorOrg)));
    }
}
