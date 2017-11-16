package com.inttra.mercury.cam.bookingnotice.model;

import com.inttra.mercury.cam.redshift.model.PartyType;
import com.inttra.mercury.cam.redshift.model.ReferenceType;

import java.util.List;
import java.util.Optional;

public final class BookingNoticeUtil {

    public static Optional<String> getReference(BookingNotice notice, ReferenceType referenceType) {

        List<Reference> references = notice.getReferences();
        if (references == null) {
            return Optional.empty();
        }

        return references.stream()
                .filter(r -> referenceType.getCode().equals(r.getType()))
                .findAny().map(Reference::getValue);
    }

    public static Optional<Party> getParty(BookingNotice notice, PartyType partyType) {

        List<Party> references = notice.getParties();
        if (references == null) {
            return Optional.empty();
        }

        return references.stream()
                .filter(r -> partyType.getCode().equals(r.getPartyType()))
                .findAny();
    }
}
