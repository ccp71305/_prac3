package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public class AuditService {

    public Audit generateAudit(final Auditable auditable, final User user) {
        final LocalDate now = ZonedDateTime.now(ZoneOffset.UTC).toLocalDate();
        final String userId = user.getLoginName();

        final Audit previousAudit = auditable.getAudit();
        return Audit.builder()
                .createdBy(previousAudit != null ? previousAudit.getCreatedBy() : userId)
                .createdDateUtc(previousAudit != null ? previousAudit.getCreatedDateUtc() : now)
                .lastModifiedBy(userId)
                .lastModifiedDateUtc(now)
                .build();
    }
}
