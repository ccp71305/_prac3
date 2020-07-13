package com.inttra.mercury.booking.inbound;

import com.amazonaws.util.CollectionUtils;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.Booking;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Channel;
import com.inttra.mercury.booking.model.Common.Artifacts.MigratedStatus;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.ParticipantModule;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.PartyLocator;
import com.inttra.mercury.booking.validation.PartyValidations;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Slf4j
@NoArgsConstructor
public class MigrationLogic {

    private static final String INTTRA_ID = "1000";
    private static final String BOOKING_MODULE= "Booking";
    private static final long INTTRAREF_SEED_VALUE = 2 *1000 *1000 *1000L;
    private BookingLocator bookingLocator;
    private PartyLocator partyLocator;
    private PartyValidations partyValidations;

    @Inject
    public MigrationLogic(BookingLocator bookingLocator, PartyLocator partyLocator, PartyValidations partyValidations) {
        this.bookingLocator = bookingLocator;
        this.partyLocator = partyLocator;
        this.partyValidations = partyValidations;
    }

    public boolean isRACMigrated(BookingRequestContract request) {
        TransactionParty resolvedBooker = partyLocator.resolveParty(request.getBooker(), INTTRA_ID);
        partyValidations.verifyBooker(request.getBooker(), resolvedBooker, request.getBookingState());

        boolean isParticipantMigrated = isParticipantMigrated(resolvedBooker, request.getChannel());
        if (isParticipantMigrated) {
            if (request.getInttraReference() != null) {
                Long inttraRefAsNumber;
                try {
                    inttraRefAsNumber = Long.parseLong(request.getInttraReference());
                } catch (NumberFormatException nfe) {
                    log.info("Dropping booking with invalid reference {}", request.getInttraReference());
                    return false;
                }
                if (inttraRefAsNumber < INTTRAREF_SEED_VALUE) {
                    log.info("Dropping old booking reference {}", request.getInttraReference());
                    return false;
                } else {
                    return true;
                }
            } else {  /// reference is null
                return request.getBookingStateValue() == BookingState.REQUEST || isBookerShipperExistsForAmendCancel(request, resolvedBooker.getPartyId());
            }
        } else {
            log.info("Dropping non-migrated booker {}", request.getBookerId());
            return false;
        }
    }

    private boolean isBookerShipperExistsForAmendCancel(BookingRequestContract request, String bookerId) {
        if ((request.getBookingStateValue() == BookingState.AMEND
                || request.getBookingStateValue() == BookingState.CANCEL)
            && !Strings.isNullOrEmpty(request.getShipmentId())) {
            List<Booking> bookings = bookingLocator.findByBookerIdAndShipmentIdIncludeCoreBooking(bookerId, request.getShipmentId());

            if(CollectionUtils.isNullOrEmpty(bookings)) {
                return true;
            } else {
                if(bookings.stream().anyMatch(Booking::isCoreBooking) && bookings.get(bookings.size() -1 ).calcState().isActive()) {
                    log.info("Dropping message for booker {} shipmentId {}", request.getBookerId(), request.getShipmentId());
                    return false;
                } else  {
                    return true;
                }
            }
        }
        return false;
    }
    
    public boolean isParticipantMigrated(TransactionParty party,Channel channel) {
        if (party != null && !Strings.isNullOrEmpty(party.getPartyId())) {
            List<ParticipantModule> moduleStatus = partyLocator.findNetworkParticipant(party.getPartyId())
                .map(NetworkParticipant::getModuleStatus)
                .orElse(Collections.emptyList());

            return moduleStatus.stream()
                .filter(m -> BOOKING_MODULE.equals(m.getModule()))
                .findFirst()
                .map(m -> compareMigratedValue(m.getMigrated(), channel)
                    && m.getMigratedDate() != null
                    && new Date().after(m.getMigratedDate()))
                .orElse(false);
        }
        return false;
    }

    private boolean compareMigratedValue(int migratedValue, Channel format) {
        try {
            Optional<MigratedStatus> migratedStatus = Arrays.stream(MigratedStatus.values()).filter(m -> m.migrationValue == migratedValue).findFirst();
            if (migratedStatus.isPresent()) {
                switch (format) {
                    case WEB:
                        return migratedStatus.get().isUIMigrated;

                    case EDI:
                        return migratedStatus.get().isEDIAndXMLMigrated;

                    case DESKTOP:
                        return migratedStatus.get().isDesktopMigrated;
                }
            }
        } catch (Exception exception) {
            log.error("Error in Migration check", exception);
            return false;
        }
        return false;
    }
}
