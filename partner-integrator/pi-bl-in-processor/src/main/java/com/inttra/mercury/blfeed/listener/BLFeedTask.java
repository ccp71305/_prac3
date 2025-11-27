package com.inttra.mercury.blfeed.listener;

import com.google.inject.Inject;
import com.inttra.mercury.blfeed.dao.BLDynamoDao;
import com.inttra.mercury.blfeed.model.BLContract;
import com.inttra.mercury.blfeed.model.BLVersion;
import com.inttra.mercury.blfeed.model.Reference;
import com.inttra.mercury.blfeed.model.TransactionParty;
import com.inttra.mercury.blfeed.model.types.CompanyPartyType;
import com.inttra.mercury.blfeed.model.types.ReferenceType;
import com.inttra.mercury.blfeed.model.types.State;
import com.inttra.mercury.blfeed.service.BLFeedService;
import com.inttra.mercury.common.exception.EException;
import com.inttra.mercury.common.support.Json;
import lombok.extern.slf4j.Slf4j;

import java.time.OffsetDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@Slf4j
public class BLFeedTask {

    private BLFeedService blFeedService;
    private BLDynamoDao blDynamoDao;

    @Inject
    public BLFeedTask(BLFeedService blFeedService, BLDynamoDao blDynamoDao) {
        this.blFeedService = blFeedService;
        this.blDynamoDao = blDynamoDao;
    }

    public final void processMessage(String message, HashMap<String, Object> jmsParamMap) throws EException {
        try {
            BLContract blContract = blFeedService.getBLDetails(message);
            String id = getId(blContract.getState(), blContract.getInttraReference());
            BLVersion blVersion = new BLVersion(id,
                    blContract.getState().toString(),
                    calcExpiresOn(),
                    blContract.getInttraReference());
            blVersion.setBlInttraReferenceNumber(blContract.getInttraReference());
            setParties(blVersion, blContract);
            setReferences(blVersion, blContract);
            blVersion.setMessage(Json.toJsonString(blContract));
            log.info("bl blVersion ->" + Json.toJsonStringPretty(blVersion));
            log.info("bl id -> {}, sequence -> {} ", id, blVersion.getSequenceNumber());
            blDynamoDao.save(blVersion);
        } catch (Exception ex) {
            log.error(message, ex);
            handleException(message, ex);
        }
    }

    private void setReferences(BLVersion blVersion, BLContract blContract) {
        for (Reference reference : blContract.getReferences()) {
            if (reference.getReferenceType() == ReferenceType.BillOfLadingNumber) {
                blVersion.setBlNumber(reference.getReferenceValue());
            } else if (reference.getReferenceType() == ReferenceType.BookingNumber) {
                blVersion.setBookingNumber(reference.getReferenceValue());
            }
        }
    }

    private void setParties(BLVersion blVersion, BLContract blContract) {
        for (TransactionParty party : blContract.getParties()) {
            if (party.getPartyRole() == CompanyPartyType.Carrier) {
                blVersion.setCarrierId(party.getPartyINTTRACompanyId());
            } else if (party.getPartyRole() == CompanyPartyType.Requestor) {
                blVersion.setRequestorId(party.getPartyINTTRACompanyId());
            } else if (party.getPartyRole() == CompanyPartyType.Shipper) {
                blVersion.setShipperId(party.getPartyINTTRACompanyId());
            }
        }
    }

    private void handleException(String blId, Throwable e) throws EException {
        String error = "Exception processing BL message with blId : " + blId;
        log.error(error, e);
        throw new EException(e);
    }

    private String getId(State state, String blIntraRef) {
        if (state == State.AdvanceNotificationDraft) {
            return UUID.randomUUID().toString();
        } else {
            List<BLVersion> blVersions = blFeedService.findByInttraReferenceNumber(blIntraRef);
            if (blVersions.stream().findFirst().isPresent())
                return blVersions.stream().findFirst().get().getId();
        }
        return UUID.randomUUID().toString();
    }

    private java.util.Date calcExpiresOn() {
        OffsetDateTime expiresOn = OffsetDateTime.now().plusDays(400);
        return java.util.Date.from(expiresOn.toInstant());
    }
}
