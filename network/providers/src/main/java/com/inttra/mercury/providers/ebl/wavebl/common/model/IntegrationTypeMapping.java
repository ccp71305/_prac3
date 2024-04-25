package com.inttra.mercury.providers.ebl.wavebl.common.model;

import com.google.common.collect.ImmutableTable;
import com.google.common.collect.Table;
import com.inttra.mercury.providers.common.model.ProviderInvocation;

import java.util.Optional;

public class IntegrationTypeMapping {

    /**
     * Status -> Wave BL current company status
     * Boolean -> connected provider invocation for organization found.
     * Integration type
     */
    private static Table<WaveBLInvocationStatus, Boolean, IntegrationType> INTEGRATION_TYPE_MAPPING;

    static {
        INTEGRATION_TYPE_MAPPING = ImmutableTable.<WaveBLInvocationStatus, Boolean, IntegrationType> builder()

                // Organization status -> None
                .put(WaveBLInvocationStatus.NONE, false, IntegrationType.Register)
                .put(WaveBLInvocationStatus.REGISTRATION_SUBMITTED, false, IntegrationType.None)
                .put(WaveBLInvocationStatus.CONNECTED, false, IntegrationType.Connect)
                .put(WaveBLInvocationStatus.ERROR, false, IntegrationType.Register)
                .put(WaveBLInvocationStatus.CONNECTION_REQUESTED, false, IntegrationType.Register)

                // Organizations -- Connected
                .put(WaveBLInvocationStatus.NONE, true, IntegrationType.Connect)
                .put(WaveBLInvocationStatus.REGISTRATION_SUBMITTED, true, IntegrationType.Connect)
                .put(WaveBLInvocationStatus.CONNECTED, true, IntegrationType.Connect)
                .put(WaveBLInvocationStatus.ERROR, true, IntegrationType.Connect)
                .put(WaveBLInvocationStatus.CONNECTION_REQUESTED, true, IntegrationType.Connect)

                .build();
    }

    public static IntegrationType getIntegrationTypeStatus(Optional<ProviderInvocation> firstConnectedProviderInvocationForOrganization, Optional<ProviderInvocation> currentCompanyProviderInvocation) {
        WaveBLInvocationStatus currentCompanyInvocationStatus = currentCompanyProviderInvocation.isPresent() ?
                WaveBLInvocationStatus.valueOf(currentCompanyProviderInvocation.get().getStatus()) : WaveBLInvocationStatus.NONE;
        IntegrationType integrationType = INTEGRATION_TYPE_MAPPING.get(currentCompanyInvocationStatus, Boolean.valueOf(firstConnectedProviderInvocationForOrganization.isPresent()));
        return integrationType != null ? integrationType : IntegrationType.None; //default to none;
    }

}
