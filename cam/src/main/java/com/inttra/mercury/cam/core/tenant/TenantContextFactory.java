package com.inttra.mercury.cam.core.tenant;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.security.Principal;

@Singleton
public class TenantContextFactory {
    public static final int SYSTEM_TENANT_ID = -1;
    private final CachingCompanyToParticipantResolver companyToParticipantResolver;

    @Inject
    public TenantContextFactory(CachingCompanyToParticipantResolver companyToParticipantResolver) {
        this.companyToParticipantResolver = companyToParticipantResolver;
    }

    public TenantContext from(Principal principal) {
        final InttraPrincipal inttraPrincipal = (InttraPrincipal) principal;
        final int globalParticipantId = companyToParticipantResolver.getGlobalParticipantId(inttraPrincipal.getCompanyId());
        TenantContext.TenantContextBuilder tenantContextBuilder = TenantContext.builder()
                .globalParticipantId(globalParticipantId)
                .networkParticipantId(inttraPrincipal.getNetworkParticipantId())
                .companyId(inttraPrincipal.getCompanyId())
                .companyName(inttraPrincipal.getCompanyName());

        if (inttraPrincipal instanceof User) {
            User user = (User) inttraPrincipal;
            tenantContextBuilder.userId(user.getUserId())
                    .emailAddress(user.getEmailAddress())
                    .loginName(user.getLoginName())
                    .firstName(user.getFirstName())
                    .surName(user.getSurName());
        }
        return tenantContextBuilder
                .build();
    }

    public TenantContext getSystemContext() {
        return TenantContext.builder()
                .loginName("SYSTEM")
                .firstName("SYSTEM")
                .surName("")
                .globalParticipantId(SYSTEM_TENANT_ID)
                .build();
    }
}
