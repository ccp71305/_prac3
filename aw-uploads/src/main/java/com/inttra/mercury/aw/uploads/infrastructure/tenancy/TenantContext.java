package com.inttra.mercury.aw.uploads.infrastructure.tenancy;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.google.common.base.Joiner;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

import java.util.function.Predicate;

import static org.apache.commons.lang3.StringUtils.SPACE;
import static org.apache.commons.lang3.StringUtils.isBlank;

@Getter
@AllArgsConstructor
@Builder
@EqualsAndHashCode
@ToString
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TenantContext implements Predicate<TenantSpecific> {
    private final int globalParticipantId;
    private final Integer networkParticipantId;
    private final Integer companyId;

    //User specific
    private Integer userId;
    private String loginName;
    private String firstName;
    private String surName;

    @Override
    public boolean test(TenantSpecific tenantSpecific) {
        return globalParticipantId == tenantSpecific.getGlobalParticipantId()
                || tenantSpecific.getGlobalParticipantId() == TenantContextFactory.SYSTEM_TENANT_ID;
    }

    public String getUserName() {
        if (isBlank(firstName) && isBlank(surName)) {
            if (isBlank(loginName)) {
                return TenantContextFactory.SYSTEM_NAME;
            }
            return loginName;
        } else {
            return Joiner.on(SPACE).skipNulls().join(firstName, surName);
        }
    }
}

