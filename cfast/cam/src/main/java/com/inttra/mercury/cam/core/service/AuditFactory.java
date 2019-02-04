package com.inttra.mercury.cam.core.service;

import com.google.common.base.Joiner;
import com.google.inject.Provider;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;

import static org.apache.commons.lang3.StringUtils.SPACE;
import static org.apache.commons.lang3.StringUtils.isBlank;

@Singleton
public class AuditFactory {
    private final Provider<Clock> clock;

    @Inject
    public AuditFactory(Provider<Clock> clock) {
        this.clock = clock;
    }

    public void populate(TenantContext context, Auditable auditable) {
        Audit audit = create(context, auditable);
        auditable.setAudit(audit);
    }

    public Audit create(TenantContext context, Auditable auditable) {
        final LocalDateTime now = ZonedDateTime.now(clock.get()).toLocalDateTime();
        final Audit previousAudit = auditable.getAudit();
        return Audit.builder()
                .createdBy(previousAudit != null ? previousAudit.getCreatedBy() : getUserName(context))
                .createdDateUtc(previousAudit != null ? previousAudit.getCreatedDateUtc() : now)
                .lastModifiedBy(getUserName(context))
                .lastModifiedDateUtc(now)
                .build();
    }

    private String getUserName(TenantContext context) {
        String firstName = context.getFirstName();
        String lastName = context.getSurName();
        if (isBlank(firstName) && isBlank(lastName)) {
            if (isBlank(context.getLoginName())) {
                return TenantContextFactory.SYSTEM_NAME;
            }
            return context.getLoginName();
        } else {
            return Joiner.on(SPACE).skipNulls().join(firstName, lastName);
        }
    }
}
