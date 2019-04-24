package com.inttra.mercury.cam.core.tenant;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.inttra.mercury.cam.core.model.TenantSpecific;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.function.Predicate;

/**
 * Each logged-in user of C-FAST is attached to company (network participant).
 * Network participants are hierarchical of 1 level (child can have at-most one parent).
 * Tenant key is parent's company Id - globalParticipantId.
 */
@Getter
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@ToString
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TenantContext implements Predicate<TenantSpecific> {
    private int globalParticipantId;
    private Integer networkParticipantId;
    private Integer companyId;

    //User specific
    private Integer userId;
    private String loginName;
    private String firstName;
    private String surName;

    private boolean shipper;

    @Override
    public boolean test(TenantSpecific tenantSpecific) {
        return globalParticipantId == tenantSpecific.getGlobalParticipantId()
                || tenantSpecific.getGlobalParticipantId() == TenantContextFactory.SYSTEM_TENANT_ID;
    }
}

