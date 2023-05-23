package com.inttra.mercury.providers.common.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderResponse;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.List;

@Slf4j
public class TestProviderInvocationService extends ProviderInvocationService {

    public static final String TEST_INV_STATUS = "Success";
    public static final String TEST_INV_REFERENCE = "ASJSK192882";
    public static final String TEST_REQUEST_ID = "123456789";

    public TestProviderInvocationService(ProviderInvocationDao providerInvocationDao,
                                         ProviderConfigurationService configurationService,
                                         NetworkParticipantReadService networkParticipantReadService) {
        super(providerInvocationDao, configurationService, networkParticipantReadService);
    }

    @Override
    protected void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        log.info("Preprocess was invoked");
        providerInvocation.setRequestId(TEST_REQUEST_ID);
    }

    @Override
    protected void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        log.info("Provider Specific process was invoked");
        providerInvocation.setResponse(TestProviderResponse.builder()
                .status(TEST_INV_STATUS)
                .responseReferenceId(TEST_INV_REFERENCE)
                .build());
        providerInvocation.setResponseId(providerInvocation.getResponse().getResponseId());
        updateResponse(inttraPrincipal, providerInvocation);
    }

    @Override
    protected void postProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        log.info("Post Process was invoked");
    }

    @Override
    protected List<String> getProviderSpecificStatus() {
        return Arrays.asList("Success", "Failed");
    }
}
