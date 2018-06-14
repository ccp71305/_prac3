package com.inttra.mercury.cam.core.tenant;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.NetworkParticipantFunction;
import com.inttra.mercury.cam.core.service.external.CachingCompanyToParticipantResolver;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;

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
        Integer inttraCompanyId = inttraPrincipal.getCompanyId();
        NetworkParticipant participant = companyToParticipantResolver.getNetworkParticipantByInttraCompanyId(inttraCompanyId)
                .orElseThrow(() ->  new NetworkParticipantNotFoundException(inttraCompanyId));

        int globalParticipantId = NetworkParticipantServiceClient.getGlobalParticipantId(participant);
        TenantContext.TenantContextBuilder tenantContextBuilder = TenantContext.builder()
                .globalParticipantId(globalParticipantId)
                .networkParticipantId(inttraPrincipal.getNetworkParticipantId())
                .companyId(inttraCompanyId)
                .companyName(inttraPrincipal.getCompanyName())
                .shipper(isShipper(participant));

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


    private boolean isShipper(NetworkParticipant networkParticipant) {
        if (networkParticipant.getNetworkFunction() != null) {
            return networkParticipant.getNetworkFunction().stream()
                    .anyMatch(function -> NetworkParticipantFunction.SHIPPER.equals(function.getFunctionCode()));
        }
        return false;
    }

    public TenantContext getSystemContext(int globalParticipantId) {
        if (globalParticipantId == 0) {
            globalParticipantId = SYSTEM_TENANT_ID;
        }
        return TenantContext.builder()
                .loginName("SYSTEM")
                .firstName("SYSTEM")
                .globalParticipantId(globalParticipantId)
                .build();
    }
}
