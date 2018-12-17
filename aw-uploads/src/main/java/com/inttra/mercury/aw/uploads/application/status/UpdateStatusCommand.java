package com.inttra.mercury.aw.uploads.application.status;

import com.inttra.mercury.aw.uploads.infrastructure.tenancy.TenantContext;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.Value;

@Value
@Builder
@EqualsAndHashCode(exclude = {"tenantContext"})
public final class UpdateStatusCommand {
    private TenantContext tenantContext;
    private String uploadTrackingId;
}
