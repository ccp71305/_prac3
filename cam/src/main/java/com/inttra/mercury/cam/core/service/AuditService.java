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

/**
 * Deprecated as uses request scope security context.
 * Use {@link AuditFactory} instead with {@link com.inttra.mercury.cam.core.tenant.TenantContext}
 */
@Slf4j
@Deprecated
public class AuditService {

    public static final String SYSTEM = "SYSTEM";

    private final Clock clock;
    private final InttraSecurityContext securityContext;

    @Inject
    public AuditService(final Clock clock, final InttraSecurityContext securityContext) {
        this.clock = clock;
        this.securityContext = securityContext;
    }

    public void fillAuditInfo(final Auditable auditable) {
        if (auditable != null) {
            String editorName = getUserNameFromSecurityContext();
            Audit audit = generateAudit(auditable, editorName);
            auditable.setAudit(audit);
        }
    }

    public Audit generateAudit(Auditable auditable) {
        return generateAudit(auditable, getUserNameFromSecurityContext());
    }

    public Audit generateAudit(Auditable auditable, String editorName) {
        final LocalDateTime now = ZonedDateTime.now(clock).toLocalDateTime();
        final Audit previousAudit = auditable.getAudit();
        return Audit.builder()
                .createdBy(previousAudit != null ? previousAudit.getCreatedBy() : editorName)
                .createdDateUtc(previousAudit != null ? previousAudit.getCreatedDateUtc() : now)
                .lastModifiedBy(editorName)
                .lastModifiedDateUtc(now)
                .build();
    }

    private String getUserNameFromSecurityContext() {
        Optional<InttraPrincipal> inttraPrincipalOptional = securityContext.tryGetCurrentPrincipal();

        String name = SYSTEM;

        if (inttraPrincipalOptional.isPresent()) {
            InttraPrincipal inttraPrincipal = inttraPrincipalOptional.get();
            if (inttraPrincipal instanceof User) {
                name = getUserName((User) inttraPrincipal);
            } else {
                name = getPrincipalName(inttraPrincipal);
            }
        }
        return name;
    }

    private String getPrincipalName(InttraPrincipal inttraPrincipal) {
        String name;
        if (inttraPrincipal instanceof User) {
            name = getUserName((User)inttraPrincipal);
        } else {
            name = inttraPrincipal.getName();
        }

        return name;
    }

    private String getUserName(User user) {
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
