package com.inttra.mercury.aw.uploads.infrastructure.tenancy;

import com.inttra.atlantida.network.participant.NetworkParticipant;
import com.inttra.atlantida.network.participant.NetworkParticipantByCompanyIdClient;
import com.inttra.atlantida.network.participant.NetworkParticipantNotFoundException;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.aw.uploads.infrastructure.utils.Result;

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

    public Result<TenantContext> from(Principal principal) {
        final InttraPrincipal inttraPrincipal = (InttraPrincipal) principal;
        Integer inttraCompanyId = inttraPrincipal.getCompanyId();
        Result<NetworkParticipant> participantOrError = networkParticipantByInttraCompanyId(inttraCompanyId);
        if (participantOrError.isFailure()) {
            return Result.failure(participantOrError.getErrors());
        }
        NetworkParticipant networkParticipant = participantOrError.get();

        int globalParticipantId = getGlobalParticipantId(networkParticipant);
        TenantContext.TenantContextBuilder tenantContextBuilder = TenantContext.builder()
                .globalParticipantId(globalParticipantId)
                .networkParticipantId(networkParticipant.getId())
                .loginName(networkParticipant.getName())
                .companyId(inttraCompanyId);

        if (inttraPrincipal instanceof User) {
            User user = (User) inttraPrincipal;
            tenantContextBuilder.userId(user.getUserId())
                    .loginName(user.getLoginName())
                    .firstName(user.getFirstName())
                    .surName(user.getSurName());
        }
        return Result.success(
                tenantContextBuilder
                        .build()
        );
    }

    public Result<TenantContext> from(Integer inttraCompanyId) {
        Result<NetworkParticipant> participantOrError = networkParticipantByInttraCompanyId(inttraCompanyId);
        if (participantOrError.isFailure()) {
            return Result.failure(participantOrError.getErrors());
        }
        NetworkParticipant networkParticipant = participantOrError.get();

        int globalParticipantId = getGlobalParticipantId(networkParticipant);
        TenantContext.TenantContextBuilder tenantContextBuilder = TenantContext.builder()
                .globalParticipantId(globalParticipantId)
                .networkParticipantId(networkParticipant.getId())
                .loginName(networkParticipant.getName())
                .companyId(inttraCompanyId);

        return Result.success(
                tenantContextBuilder
                        .build()
        );
    }

    private Result<NetworkParticipant> networkParticipantByInttraCompanyId(Integer inttraCompanyId) {
        try {
            return Result.success(companyToParticipantResolver.getNetworkParticipantByInttraCompanyId(inttraCompanyId));
        } catch (NetworkParticipantNotFoundException ex) {
            return Result.failure(ex.getMessage());
        }
    }

    private int getGlobalParticipantId(NetworkParticipant networkParticipant) {
        final Integer globalParentId = networkParticipant.getGlobalParentId();
        return globalParentId != null ? globalParentId : networkParticipant.getId();
    }
}
