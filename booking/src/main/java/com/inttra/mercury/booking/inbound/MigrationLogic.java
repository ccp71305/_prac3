package com.inttra.mercury.booking.inbound;

import com.amazonaws.util.CollectionUtils;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.booking.inbound.confirmation.ConfirmPendingMessage;
import com.inttra.mercury.booking.model.BookingRequestContract;
import com.inttra.mercury.booking.model.BookingState;
import com.inttra.mercury.booking.model.Common.Artifacts.NetworkParticipant;
import com.inttra.mercury.booking.model.Common.Artifacts.ParticipantModule;
import com.inttra.mercury.booking.model.Common.Artifacts.TransactionParty;
import com.inttra.mercury.booking.model.INTTRACommon.Types.PartyRole;
import com.inttra.mercury.booking.service.BookingLocator;
import com.inttra.mercury.booking.service.PartyLocator;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@NoArgsConstructor
public class MigrationLogic {

    private static final String INTTRA_ID = "1000";
    private static final String BOOKING_MODULE= "Booking";
    private static final long INTTRAREF_SEED_VALUE = 2 *1000 *1000 *1000L;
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

    public boolean cpdHasMigratedParties(ConfirmPendingMessage carrierRequest) {
        TransactionParty resolvedCarrier = partyLocator.resolveParty(carrierRequest.getCarrier(), INTTRA_ID);
        if(resolvedCarrier != null) {
            List<TransactionParty> headerPartyList = carrierRequest.getParties().stream().filter(Objects::nonNull)
                    .filter(x -> !PartyRole.Carrier.equals(x.calcPartyRole())).collect(Collectors.toList());

            for (TransactionParty unresolvedParty : headerPartyList) {
                TransactionParty resolvedParty = partyLocator.resolveParty(unresolvedParty, resolvedCarrier.getPartyINTTRACompanyId());
                if(isParticipantMigrated(resolvedParty)) {
                    return true;
                }
            }
        }
        return false;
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
        TransactionParty party = partyLocator.resolveParty(request.getBooker(), INTTRA_ID);
        return isParticipantMigrated(party);
    }
    
    public boolean isParticipantMigrated(TransactionParty party) {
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
