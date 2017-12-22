package com.inttra.mercury.cam.core.service;

import com.google.common.base.Joiner;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.model.Audit;
import com.inttra.mercury.cam.core.model.Auditable;
import lombok.extern.slf4j.Slf4j;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.ZonedDateTime;
import java.util.Optional;

import static org.apache.commons.lang3.StringUtils.SPACE;
import static org.apache.commons.lang3.StringUtils.isBlank;

@Slf4j
public class AuditService {

    private static final String SYSTEM = "SYSTEM";

    private final Clock clock;
    private final InttraSecurityContext userContext;

    @Inject
    public AuditService(final Clock clock, final InttraSecurityContext securityContext) {
        this.clock = clock;
        this.userContext = securityContext;
    }

    /**
     * Use AuditService#fillAuditInfo instead
     */
    @Deprecated
    public Audit generateAuditOld(final Auditable auditable, final InttraPrincipal user) {
        final LocalDateTime now = ZonedDateTime.now(clock).toLocalDateTime();
        final String userId = user.getName();

        final Audit previousAudit = auditable.getAudit();
        return Audit.builder()
                .createdBy(previousAudit != null ? previousAudit.getCreatedBy() : userId)
                .createdDateUtc(previousAudit != null ? previousAudit.getCreatedDateUtc() : now)
                .lastModifiedBy(userId)
                .lastModifiedDateUtc(now)
                .build();
    }

    public void fillAuditInfo(final Auditable auditable) {
        if (auditable != null) {
            Audit audit = generateAudit(auditable);
            auditable.setAudit(audit);
        }
    }

    private Audit generateAudit(final Auditable auditable) {
        final LocalDateTime now = ZonedDateTime.now(clock).toLocalDateTime();
        final String name = getUserName();

        final Audit previousAudit = auditable.getAudit();
        return Audit.builder()
                .createdBy(previousAudit != null ? previousAudit.getCreatedBy() : name)
                .createdDateUtc(previousAudit != null ? previousAudit.getCreatedDateUtc() : now)
                .lastModifiedBy(name)
                .lastModifiedDateUtc(now)
                .build();
    }

    private String getUserName() {
        Optional<User> currentUser = userContext.tryGetCurrentUser();

        if (!currentUser.isPresent()) {
            return userContext.tryGetCurrentPrincipal()
                    .map(InttraPrincipal::getName).orElse(SYSTEM);
        }

        User user = currentUser.get();
        String firstName = user.getFirstName();
        String lastName = user.getSurName();
        String name;
        if (isBlank(firstName) && isBlank(lastName)) {
            name = user.getLoginName();
        } else {
            name = Joiner.on(SPACE).skipNulls().join(firstName, lastName);
        }
        return name;
    }
}
