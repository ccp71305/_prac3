package com.inttra.mercury.cam.core.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.tenant.TenantContext;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

@Singleton
public class AuditFactory {
    private final Clock clock;

    @Inject
    public AuditFactory(Clock clock) {
        this.clock = clock;
    }


    public Audit create(TenantContext context, Auditable auditable) {
        InttraPrincipal principal = context.getPrincipal();
        final LocalDateTime now = ZonedDateTime.now(clock).toLocalDateTime();
        final Audit previousAudit = auditable.getAudit();
        return Audit.builder()
                .createdBy(previousAudit != null ? previousAudit.getCreatedBy() : principal.calcFullName())
                .createdDateUtc(previousAudit != null ? previousAudit.getCreatedDateUtc() : now)
                .lastModifiedBy(principal.calcFullName())
                .lastModifiedDateUtc(now)
                .build();
    }
}
