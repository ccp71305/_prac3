package com.inttra.mercury.booking.inbound;

import com.amazonaws.util.CollectionUtils;
import com.google.common.base.Strings;
import com.google.inject.Inject;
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
import org.apache.commons.lang3.StringUtils;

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
        boolean isParticipantMigrated = isParticipantMigrated(request);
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
                return request.getBookingStateValue() == BookingState.REQUEST || isBookerShipperExistsForAmendCancel(request);
            }
        } else {
            log.info("Dropping non-migrated booker {}", request.getBookerId());
            return false;
        }
    }

    private boolean isBookerShipperExistsForAmendCancel(BookingRequestContract request) {

        if ((request.getBookingStateValue() == BookingState.AMEND || request.getBookingStateValue() == BookingState.CANCEL)
            && !Strings.isNullOrEmpty(request.getShipmentId())) {

        	String bookerId = request.getBookerId();
        	if (StringUtils.isEmpty(bookerId)) {
        		// could be alias, try to resolve
        		TransactionParty booker = partyLocator.resolveParty(request.getBooker(), INTTRA_ID);
        		bookerId = booker != null ? booker.getPartyINTTRACompanyId() : null;
        	}

        	boolean found = !StringUtils.isEmpty(bookerId) && !CollectionUtils.isNullOrEmpty(
                bookingLocator.findByBookerIdAndShipmentId(bookerId, request.getShipmentId()));
            if(!found) {
                log.info("Dropping message for booker {} shipmentId {}", request.getBookerId(), request.getShipmentId());
            }
            return found;
        }
        return false;
    }

    private boolean isParticipantMigrated(BookingRequestContract request) {
        TransactionParty resolvedParty = partyLocator.resolveParty(request.getBooker(), INTTRA_ID);
        partyValidations.verifyBooker(request.getBooker(), resolvedParty, request.getBookingState());
        return isParticipantMigrated(resolvedParty, request.getChannel());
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
