package com.inttra.mercury.providers.ebl.testProvider.service;

import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.status.Failure;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Success;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import com.inttra.mercury.providers.common.service.ProviderConfigurationService;
import com.inttra.mercury.providers.common.service.ProviderInvocationService;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderResponse;
import com.inttra.mercury.providers.ebl.testProvider.model.TestProviderStatus;
import lombok.extern.slf4j.Slf4j;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.providers.ebl.testProvider.model.TestProviderStatus.FAILURE;
import static com.inttra.mercury.providers.ebl.testProvider.model.TestProviderStatus.NONE;
import static com.inttra.mercury.providers.ebl.testProvider.model.TestProviderStatus.SUCCESS;

@Slf4j
public class TestProviderInvocationService extends ProviderInvocationService {

    public static final String TEST_INV_STATUS = "Success";
    public static final String TEST_INV_REFERENCE = "ASJSK192882";
    public static final String TEST_REQUEST_ID = "123456789";

    public static Map<Transition, TransitionResult> STATUS_TRANSITION_MAPPING = buildStateTransitionMapping();

    private static Map<Transition, TransitionResult> buildStateTransitionMapping() {
        Map<Transition, TransitionResult> transitionResultMap = new HashMap<>();
        transitionResultMap.put(new Transition(Optional.of(NONE), SUCCESS), new Success(SUCCESS));
        transitionResultMap.put(new Transition(Optional.of(NONE), FAILURE), new Success(FAILURE));
        transitionResultMap.put(new Transition(Optional.of(NONE), NONE), new Failure(NONE, NONE));

        transitionResultMap.put(new Transition(Optional.of(SUCCESS), NONE), new Failure(SUCCESS, NONE));
        transitionResultMap.put(new Transition(Optional.of(SUCCESS), SUCCESS), new Success(SUCCESS));
        transitionResultMap.put(new Transition(Optional.of(SUCCESS), FAILURE), new Failure(SUCCESS, FAILURE));

        transitionResultMap.put(new Transition(Optional.of(FAILURE), NONE), new Failure(FAILURE, NONE));
        transitionResultMap.put(new Transition(Optional.of(FAILURE), SUCCESS), new Failure(FAILURE, SUCCESS));
        transitionResultMap.put(new Transition(Optional.of(FAILURE), FAILURE), new Failure(FAILURE, FAILURE));

        return transitionResultMap;
    }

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
    protected List<Status> getProviderSpecificStatus() {
        return Arrays.asList(TestProviderStatus.values());
    }

    @Override
    protected Map<Transition, TransitionResult> getStatusTransitionMap() {
        return STATUS_TRANSITION_MAPPING;
    }

    @Override
    protected Status getNoneStatus() {
        return NONE;
    }

    @Override
    protected Status getToStatus(String statusValue) {
        Status toStatus = getProviderStatusFromValue(statusValue);
        return getNoneStatus().equals(toStatus) ? SUCCESS : toStatus;
    }
}
