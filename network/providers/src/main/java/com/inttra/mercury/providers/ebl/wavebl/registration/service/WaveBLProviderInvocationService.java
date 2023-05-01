package com.inttra.mercury.providers.ebl.wavebl.registration.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.wavebl.registration.client.WaveBlClient;
import com.inttra.mercury.providers.ebl.wavebl.registration.model.WaveBLInvocationStatus;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
public class WaveBLProviderInvocationService extends ProviderInvocationService {

    private WaveBlClient waveBlClient;

    @Inject
    public WaveBLProviderInvocationService(WaveBlClient waveBlClient) {
        super();
        this.waveBlClient = waveBlClient;
    }

    @Override
    protected void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {

    }

    @Override
    protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        /**
         * case 1: Positive
         *  Update status to 'SUBMITTED'
         *
         *  case 1: Negative -> Validation Error from WaveBL / Service not found.
         *      Create -  WaveBLInttraResponse
         *                  Add error details
         *                  Update status  - failed
         *           UpdateResponse(providerInvocation);
         *
         *
         */

    }

    @Override
    protected void postProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {

    }

    @Override
    protected List<String> getProviderSpecificStatus() {
        return Arrays.stream(WaveBLInvocationStatus.values()).map(Enum::name).collect(Collectors.toList());
    }
}
