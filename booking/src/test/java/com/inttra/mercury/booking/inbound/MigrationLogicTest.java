package com.inttra.mercury.booking.inbound;

import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.ParticipantModule;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.validation.PartyValidations;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Date;
import java.util.Optional;

public class MigrationLogicTest {
    
    BookingLocator bookingLocator;
    PartyValidations partyValidations;
    PartyLocator partyLocator;
    MigrationLogic migrationLogic;
    
    @BeforeEach
    public void setUp() {
        partyLocator = Mockito.mock(PartyLocator.class);
        bookingLocator = Mockito.mock(BookingLocator.class);
        partyValidations = Mockito.mock(PartyValidations.class);
        migrationLogic = new MigrationLogic(bookingLocator, partyLocator, partyValidations);
    }

    @Test
    public void isRACMigrated_returnsFalseWhenInttraReferenceIsInvalid() {
        BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
        Mockito.when(request.getBooker()).thenReturn(new TransactionParty());
        Mockito.when(request.getInttraReference()).thenReturn("INVALID_REF");
        Mockito.when(request.getChannel()).thenReturn(Channel.WEB);

        TransactionParty resolvedBooker = Mockito.mock(TransactionParty.class);
        Mockito.when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(resolvedBooker);
        Mockito.when(resolvedBooker.getPartyId()).thenReturn("PARTY_ID");

        boolean result = migrationLogic.isRACMigrated(request);

        Assertions.assertFalse(result);
    }

    @Test
    public void isRACMigrated_returnsFalseWhenParticipantIsNotMigrated() {
        BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
        Mockito.when(request.getBooker()).thenReturn(new TransactionParty());
        Mockito.when(request.getInttraReference()).thenReturn("2000000001");
        Mockito.when(request.getChannel()).thenReturn(Channel.WEB);

        TransactionParty resolvedBooker = Mockito.mock(TransactionParty.class);
        Mockito.when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(resolvedBooker);
        Mockito.when(resolvedBooker.getPartyId()).thenReturn("PARTY_ID");
        Mockito.when(partyLocator.findNetworkParticipant(Mockito.anyString())).thenReturn(Optional.empty());

        boolean result = migrationLogic.isRACMigrated(request);

        Assertions.assertFalse(result);
    }

    @Test
    public void isRACMigrated_returnsTrueWhenParticipantIsMigratedAndReferenceIsValid() {
        BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
        Mockito.when(request.getBooker()).thenReturn(new TransactionParty());
        Mockito.when(request.getInttraReference()).thenReturn("2000000001");
        Mockito.when(request.getChannel()).thenReturn(Channel.WEB);

        TransactionParty resolvedBooker = Mockito.mock(TransactionParty.class);
        Mockito.when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(resolvedBooker);
        Mockito.when(resolvedBooker.getPartyId()).thenReturn("PARTY_ID");

        ParticipantModule module = Mockito.mock(ParticipantModule.class);
        Mockito.when(module.getModule()).thenReturn("Booking");
        Mockito.when(module.getMigrated()).thenReturn(1);
        Mockito.when(module.getMigratedDate()).thenReturn(new Date(System.currentTimeMillis() - 1000));

        NetworkParticipant participant = Mockito.mock(NetworkParticipant.class);
        Mockito.when(participant.getModuleStatus()).thenReturn(Collections.singletonList(module));
        Mockito.when(partyLocator.findNetworkParticipant(Mockito.anyString())).thenReturn(Optional.of(participant));

        boolean result = migrationLogic.isRACMigrated(request);

        Assertions.assertTrue(result);
    }

    @Test
    public void isRACMigrated_returnsTrueWhenInttraReferenceIsNullAndStateIsAmendAndNoBookingsFound() {
        BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
        TransactionParty booker = new TransactionParty();
        Mockito.when(request.getBooker()).thenReturn(booker);
        Mockito.when(request.getInttraReference()).thenReturn(null);
        Mockito.when(request.getChannel()).thenReturn(Channel.WEB);
        Mockito.when(request.getBookingState()).thenReturn(BookingState.AMEND);
        Mockito.when(request.getBookingStateValue()).thenReturn(BookingState.AMEND);
        Mockito.when(request.getShipmentId()).thenReturn("SHIPMENT_ID");

        TransactionParty resolvedBooker = Mockito.mock(TransactionParty.class);
        Mockito.when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(resolvedBooker);
        Mockito.when(resolvedBooker.getPartyId()).thenReturn("PARTY_ID");
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .moduleStatus(Collections.singletonList(ParticipantModule.builder()
                                .module("Booking")
                                .migrated(5)
                                .migratedDate(new Date(System.currentTimeMillis() - 1000))
                                .id(123)
                        .build()))
                .build();
        Mockito.when(partyLocator.findNetworkParticipant(Mockito.anyString()))
                .thenReturn(Optional.of(networkParticipant));
        Mockito.when(bookingLocator.findByBookerIdAndShipmentIdIncludeCoreBooking(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Collections.emptyList());

        boolean result = migrationLogic.isRACMigrated(request);

        Assertions.assertTrue(result);
    }

    @Test
    public void isRACMigrated_returnsFalseWhenInttraReferenceIsNullAndStateIsAmendAndCoreBookingFound() {
        BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
        TransactionParty booker = new TransactionParty();
        Mockito.when(request.getBooker()).thenReturn(booker);
        Mockito.when(request.getInttraReference()).thenReturn(null);
        Mockito.when(request.getChannel()).thenReturn(Channel.WEB);
        Mockito.when(request.getBookingState()).thenReturn(BookingState.AMEND);
        Mockito.when(request.getBookingStateValue()).thenReturn(BookingState.AMEND);
        Mockito.when(request.getShipmentId()).thenReturn("SHIPMENT_ID");

        TransactionParty resolvedBooker = Mockito.mock(TransactionParty.class);
        Mockito.when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(resolvedBooker);
        Mockito.when(resolvedBooker.getPartyId()).thenReturn("PARTY_ID");
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .moduleStatus(Collections.singletonList(ParticipantModule.builder()
                        .module("Booking")
                        .migrated(5)
                        .migratedDate(new Date(System.currentTimeMillis() - 1000))
                        .id(123)
                        .build()))
                .build();
        Mockito.when(partyLocator.findNetworkParticipant(Mockito.anyString()))
                .thenReturn(Optional.of(networkParticipant));

        Booking coreBooking = Mockito.mock(Booking.class);
        Mockito.when(coreBooking.isCoreBooking()).thenReturn(true);
        Mockito.when(bookingLocator.findByBookerIdAndShipmentIdIncludeCoreBooking(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Collections.singletonList(coreBooking));

        boolean result = migrationLogic.isRACMigrated(request);

        Assertions.assertFalse(result);
    }
    @Test
    public void isRACMigrated_returnsFalseWhenInttraReferenceIsNullAndStateIsAmendAndCoreBookingNotFound() {
        BookingRequestContract request = Mockito.mock(BookingRequestContract.class);
        TransactionParty booker = new TransactionParty();
        Mockito.when(request.getBooker()).thenReturn(booker);
        Mockito.when(request.getInttraReference()).thenReturn(null);
        Mockito.when(request.getChannel()).thenReturn(Channel.WEB);
        Mockito.when(request.getBookingState()).thenReturn(BookingState.AMEND);
        Mockito.when(request.getBookingStateValue()).thenReturn(BookingState.AMEND);
        Mockito.when(request.getShipmentId()).thenReturn("SHIPMENT_ID");

        TransactionParty resolvedBooker = Mockito.mock(TransactionParty.class);
        Mockito.when(partyLocator.resolveParty(Mockito.any(), Mockito.any())).thenReturn(resolvedBooker);
        Mockito.when(resolvedBooker.getPartyId()).thenReturn("PARTY_ID");
        NetworkParticipant networkParticipant = NetworkParticipant.builder()
                .moduleStatus(Collections.singletonList(ParticipantModule.builder()
                        .module("Booking")
                        .migrated(5)
                        .migratedDate(new Date(System.currentTimeMillis() - 1000))
                        .id(123)
                        .build()))
                .build();
        Mockito.when(partyLocator.findNetworkParticipant(Mockito.anyString()))
                .thenReturn(Optional.of(networkParticipant));

        Booking coreBooking = Mockito.mock(Booking.class);
        Mockito.when(coreBooking.isCoreBooking()).thenReturn(false);
        Mockito.when(bookingLocator.findByBookerIdAndShipmentIdIncludeCoreBooking(Mockito.anyString(), Mockito.anyString()))
                .thenReturn(Collections.singletonList(coreBooking));

        boolean result = migrationLogic.isRACMigrated(request);

        Assertions.assertTrue(result);
    }


}
