package com.inttra.mercury.booking.networkservices.participant;


import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.Contract;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.networkservices.participant.model.ParticipantHierarchy;
import com.inttra.mercury.booking.networkservices.partnerships.PartnershipService;
import com.inttra.mercury.booking.validation.ValidationContext;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.awt.print.Book;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class SubmitterPartyValidatorTest {
    NetworkParticipantService networkParticipantService;

    PartnershipService partnershipService;

    SubmitterPartyValidator submitterPartyValidator;

    @BeforeEach
    public void setUp() {
        networkParticipantService = Mockito.mock(NetworkParticipantService.class);
        partnershipService = Mockito.mock(PartnershipService.class);
        submitterPartyValidator = new SubmitterPartyValidator(networkParticipantService, partnershipService);
    }

    @Test
    public void testSubmitterPartyInHierarchyActorSameAsBooker() {
        ValidationContext context = Mockito.mock(ValidationContext.class);
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(222222);
        Mockito.when(context.getActor()).thenReturn(inttraPrincipal);

        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Carrier, TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("111111").build());
        partyMap.put(PartyRole.Booker, TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());
        Mockito.when(context.getResolvedParties()).thenReturn(partyMap);

       // Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).inttraCompanyId("11111").build()));
       // Mockito.when(networkParticipantService.getAllChildren(Mockito.anyString())).thenReturn(Optional.ofNullable(getParticipantHeirarchies()));


        boolean result = submitterPartyValidator.submitterPartyInHierarchy(context);

        Assertions.assertTrue(result);

    }


    @Test
    public void testSubmitterPartyInHierarchyActorSameAsBooker_WBooking() {
        ValidationContext context = Mockito.mock(ValidationContext.class);
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(222222);
        Mockito.when(context.getActor()).thenReturn(inttraPrincipal);

        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Carrier, TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("111111").build());
        partyMap.put(PartyRole.Booker, TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());
        Mockito.when(context.getResolvedParties()).thenReturn(partyMap);
        Booking booking = new Booking();
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        booking.setDetails(Collections.singletonList(detail0));
        Mockito.when(context.getBooking()).thenReturn(booking);
        Mockito.when(context.getBooker()).thenReturn(TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());

         //Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).inttraCompanyId("11111").build()));
         //Mockito.when(networkParticipantService.getAllChildren(Mockito.anyString())).thenReturn(Optional.ofNullable(getParticipantHeirarchies()));


        boolean result = submitterPartyValidator.submitterPartyInHierarchy(context);

        Assertions.assertTrue(result);

    }


    @Test
    public void testSubmitterPartyInHierarchyActorNotBooker_NoGlblPrnt() {
        ValidationContext context = Mockito.mock(ValidationContext.class);
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(222223);
        Mockito.when(context.getActor()).thenReturn(inttraPrincipal);

        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        TransactionParty carrier =TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("111111").build();
        TransactionParty booker = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build();
        TransactionParty forwarder = TransactionParty.builder().partyRole(PartyRole.Forwarder.toString()).partyINTTRACompanyId("222223").build();

        partyMap.put(PartyRole.Carrier, carrier);
        partyMap.put(PartyRole.Booker, booker);
        partyMap.put(PartyRole.Forwarder, forwarder);
        Mockito.when(context.getResolvedParties()).thenReturn(partyMap);
        Booking booking = new Booking();
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setForwarderId("222223");
        BookingRequestContract contract = new BookingRequestContract();
        contract.setParties(Arrays.asList(carrier,booker,forwarder));
        detail0.setPayload(contract);
        booking.setDetails(Collections.singletonList(detail0));
        Mockito.when(context.getBooking()).thenReturn(booking);
        Mockito.when(context.getBooker()).thenReturn(TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());

         Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).inttraCompanyId("11111").build()));
         Mockito.when(networkParticipantService.getAllChildren(Mockito.anyString())).thenReturn(Optional.ofNullable(getParticipantHeirarchies()));


        boolean result = submitterPartyValidator.submitterPartyInHierarchy(context);

        Assertions.assertTrue(result);

    }

    @Test
    public void testSubmitterPartyInHierarchyActorNotBooker_WGlblPrnt() {
        ValidationContext context = Mockito.mock(ValidationContext.class);
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(222223);
        Mockito.when(context.getActor()).thenReturn(inttraPrincipal);

        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        TransactionParty carrier =TransactionParty.builder().partyRole(PartyRole.Carrier.toString()).partyINTTRACompanyId("111111").build();
        TransactionParty booker = TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build();
        TransactionParty forwarder = TransactionParty.builder().partyRole(PartyRole.Forwarder.toString()).partyINTTRACompanyId("222223").build();

        partyMap.put(PartyRole.Carrier, carrier);
        partyMap.put(PartyRole.Booker, booker);
        partyMap.put(PartyRole.Forwarder, forwarder);
        Mockito.when(context.getResolvedParties()).thenReturn(partyMap);
        Booking booking = new Booking();
        BookingDetail detail0 = new BookingDetail();
        detail0.setState(BookingState.REQUEST);
        detail0.setForwarderId("222223");
        BookingRequestContract contract = new BookingRequestContract();
        contract.setParties(Arrays.asList(carrier,booker,forwarder));
        detail0.setPayload(contract);
        booking.setDetails(Collections.singletonList(detail0));
       // Mockito.when(context.getBooking()).thenReturn(booking);
       // Mockito.when(context.getBooker()).thenReturn(TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());

        Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).inttraCompanyId("222223").globalParentId(98765).build()));
        Mockito.when(networkParticipantService.getParticipantsByParentId(Mockito.anyInt())).thenReturn(Collections.singletonList(NetworkParticipant.builder().id(111).inttraCompanyId("222223").build()));
        Mockito.when(networkParticipantService.getByNetworkParticipantId(Mockito.anyInt())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).inttraCompanyId("222223").build()));


        boolean result = submitterPartyValidator.submitterPartyInHierarchy(context);

        Assertions.assertTrue(result);

    }

    public List<ParticipantHierarchy> getParticipantHeirarchies(){

        return Collections.singletonList( ParticipantHierarchy.builder().childInttraCompanyId(222223).build());
    }

    @Test
    public void testSubmitterPartyInPartnershipRelation_ActorSameAsBooker() {
        ValidationContext context = Mockito.mock(ValidationContext.class);
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(222222);
        Mockito.when(context.getActor()).thenReturn(inttraPrincipal);

        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Booker, TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());
        Mockito.when(context.getResolvedParties()).thenReturn(partyMap);

        boolean result = submitterPartyValidator.submitterPartyInPartnershipRelation(context);

        Assertions.assertTrue(result);
    }

    @Test
    public void testSubmitterPartyInPartnershipRelation_ActorNotBooker_WithPartnership() {
        ValidationContext context = Mockito.mock(ValidationContext.class);
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(222223);
        Mockito.when(context.getActor()).thenReturn(inttraPrincipal);

        Mockito.when(partnershipService.getPartnershipParticipants(Mockito.anyInt()))
                .thenReturn(Collections.singletonList(NetworkParticipant.builder().inttraCompanyId("222222").build()));
        Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).inttraCompanyId("222223").globalParentId(98765).build()));
        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Booker, TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());
        Mockito.when(context.getResolvedParties()).thenReturn(partyMap);

        boolean result = submitterPartyValidator.submitterPartyInPartnershipRelation(context);

        Assertions.assertTrue(result);
    }

    @Test
    public void testSubmitterPartyInPartnershipRelation_ActorNotBooker_NoPartnership() {
        ValidationContext context = Mockito.mock(ValidationContext.class);
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(222223);
        Mockito.when(context.getActor()).thenReturn(inttraPrincipal);

        Mockito.when(partnershipService.getPartnershipParticipants(Mockito.anyInt()))
                .thenReturn(Collections.emptyList());

        Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).inttraCompanyId("222223").globalParentId(98765).build()));

        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Booker, TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());
        Mockito.when(context.getResolvedParties()).thenReturn(partyMap);

        boolean result = submitterPartyValidator.submitterPartyInPartnershipRelation(context);

        Assertions.assertFalse(result);
    }

    @Test
    public void testSubmitterPartyInPartnershipRelation_WebApplicationException() {
        ValidationContext context = Mockito.mock(ValidationContext.class);
        InttraPrincipal inttraPrincipal = new InttraPrincipal();
        inttraPrincipal.setCompanyId(222223);
        Mockito.when(context.getActor()).thenReturn(inttraPrincipal);

        Mockito.when(partnershipService.getPartnershipParticipants(Mockito.anyInt()))
                .thenThrow(new WebApplicationException(Response.Status.NOT_FOUND));
        Mockito.when(networkParticipantService.getByInttraCompanyId(Mockito.anyString())).thenReturn(Optional.ofNullable(NetworkParticipant.builder().id(111).inttraCompanyId("222223").globalParentId(98765).build()));
        Map<PartyRole, TransactionParty> partyMap = new HashMap<>();
        partyMap.put(PartyRole.Booker, TransactionParty.builder().partyRole(PartyRole.Booker.toString()).partyINTTRACompanyId("222222").build());
        Mockito.when(context.getResolvedParties()).thenReturn(partyMap);

        boolean result = submitterPartyValidator.submitterPartyInPartnershipRelation(context);

        Assertions.assertFalse(result);
    }

}
