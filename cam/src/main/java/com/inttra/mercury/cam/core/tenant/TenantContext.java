package com.inttra.mercury.cam.core.tenant;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import lombok.Builder;
import lombok.Value;

import java.util.function.Predicate;

/**
 * Each logged-in user of C-FAST is attached to company (network participant).
 * Network participants are hierarchical of 1 level (child can have at-most one parent).
 * Tenant key is parent's company Id - globalParticipantId.
 */
@Value
@Builder
public class TenantContext implements Predicate<TenantSpecific> {
    private final int globalParticipantId;
    private final InttraPrincipal principal;

    @Override
    public boolean test(TenantSpecific tenantSpecific) {
        return globalParticipantId == tenantSpecific.getGlobalParticipantId();
    }
}
