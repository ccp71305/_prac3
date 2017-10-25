package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public class AuditService {

    private final Clock clock;

    public AuditService() {
        this(Clock.system(ZoneOffset.UTC));
    }

    public AuditService(Clock clock) {
        this.clock = clock;
    }

    public Audit generateAudit(final Auditable auditable, final InttraPrincipal user) {
        final LocalDate now = ZonedDateTime.now(clock).toLocalDate();
        final String userId = user.getName();

        final Audit previousAudit = auditable.getAudit();
        return Audit.builder()
                .createdBy(previousAudit != null ? previousAudit.getCreatedBy() : userId)
                .createdDateUtc(previousAudit != null ? previousAudit.getCreatedDateUtc() : now)
                .lastModifiedBy(userId)
                .lastModifiedDateUtc(now)
                .build();
    }
}
