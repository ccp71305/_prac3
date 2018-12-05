package com.inttra.mercury.aw.uploads.infrastructure.tenancy;

import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.atlantida.network.participant.NetworkParticipantByCompanyIdClient;
import com.inttra.atlantida.network.participant.NetworkParticipantNotFoundException;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.security.Principal;

@Singleton
public class TenantContextFactory {
    public static final int SYSTEM_TENANT_ID = -1;
    public static final String SYSTEM_NAME = "SYSTEM";

    private final NetworkParticipantByCompanyIdClient companyToParticipantResolver;

    @Inject
    public TenantContextFactory(NetworkParticipantByCompanyIdClient companyToParticipantResolver) {
        this.companyToParticipantResolver = companyToParticipantResolver;
    }

    public TenantContext from(Principal principal) throws NetworkParticipantNotFoundException {
        final InttraPrincipal inttraPrincipal = (InttraPrincipal) principal;
        Integer inttraCompanyId = inttraPrincipal.getCompanyId();
        NetworkParticipant participant = companyToParticipantResolver.getNetworkParticipantByInttraCompanyId(inttraCompanyId);

        int globalParticipantId = getGlobalParticipantId(participant);
        TenantContext.TenantContextBuilder tenantContextBuilder = TenantContext.builder()
                .globalParticipantId(globalParticipantId)
                .networkParticipantId(inttraPrincipal.getNetworkParticipantId())
                .loginName(inttraPrincipal.getName())
                .companyId(inttraCompanyId);

        if (inttraPrincipal instanceof User) {
            User user = (User) inttraPrincipal;
            tenantContextBuilder.userId(user.getUserId())
                    .loginName(user.getLoginName())
                    .firstName(user.getFirstName())
                    .surName(user.getSurName());
        }
        return tenantContextBuilder
                .build();
    }

    private int getGlobalParticipantId(NetworkParticipant networkParticipant) {
        final Integer globalParentId = networkParticipant.getGlobalParentId();
        return globalParentId != null ? globalParentId : networkParticipant.getId();
    }
}
