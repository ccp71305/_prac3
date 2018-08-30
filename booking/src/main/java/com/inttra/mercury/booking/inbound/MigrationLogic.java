package com.inttra.mercury.booking.inbound;

import com.amazonaws.util.CollectionUtils;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.ParticipantModule;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.PartyLocator;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import java.util.Date;
import java.util.List;

@Slf4j
@NoArgsConstructor
public class MigrationLogic {

    private static final String INTTRA_ID = "1000";
    private static final String BOOKING_MODULE= "Booking";
    private BookingLocator bookingLocator;
    private PartyLocator partyLocator;

    @Inject
    public MigrationLogic(BookingLocator bookingLocator, PartyLocator partyLocator) {
        this.bookingLocator = bookingLocator;
        this.partyLocator = partyLocator;
    }

    public boolean isRACMigrated(BookingRequestContract request) {
        boolean isParticipantMigrated = isParticipantMigrated(request);
        if (isParticipantMigrated) {
             if (request.getInttraReference() != null && request.getInttraReference().length() < 14) {
                log.info("Dropping old booking reference {}", request.getInttraReference());
                return false;
            } else if (request.getInttraReference() != null && request.getInttraReference().length() >= 14) {
                return true;
            } else {
                boolean isRequestWithoutRef = request.getInttraReference() == null && request.getBookingStateValue() == BookingState.REQUEST;
                return isParticipantMigrated && (isRequestWithoutRef || isBookerShipperExists(request));
            }
        } else {
            log.info("Dropping non-migrated booker {}", request.getBookerId());
            return false;
        }
    }

    private boolean isBookerShipperExists(BookingRequestContract request) {

        if (request.getInttraReference() == null
            && (request.getBookingStateValue() == BookingState.AMEND || request.getBookingStateValue() == BookingState.CANCEL)
            && !Strings.isNullOrEmpty(request.getBookerId())
            && !Strings.isNullOrEmpty(request.getShipmentId())) {

            boolean found = !CollectionUtils.isNullOrEmpty(
                bookingLocator.findByBookerIdAndShipmentId(request.getBookerId(), request.getShipmentId()));
            if(!found) {
                log.info("Dropping message for booker {} shipmentId {}", request.getBookerId(), request.getShipmentId());
            }
            return found;
        }
        return false;
    }

    private boolean isParticipantMigrated(BookingRequestContract request) {
        TransactionParty party = partyLocator.resolveParty(request.getBooker(), INTTRA_ID);
        if (party != null && !Strings.isNullOrEmpty(party.getPartyId())) {
            List<ParticipantModule> moduleStatus = partyLocator.findNetworkParticipant(party.getPartyId())
                .map(NetworkParticipant::getModuleStatus)
                .orElse(Collections.emptyList());

            return moduleStatus.stream()
                .filter(m -> BOOKING_MODULE.equals(m.getModule()))
                .findFirst()
                .map(m -> m.getMigrated()
                    && m.getMigratedDate() != null
                    && new Date().after(m.getMigratedDate()))
                .orElse(false);
        }
        return false;
    }
}
