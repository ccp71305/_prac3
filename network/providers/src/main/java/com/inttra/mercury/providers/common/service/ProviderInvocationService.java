package com.inttra.mercury.providers.common.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantReadService;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.status.Status;
import com.inttra.mercury.providers.common.model.status.Transition;
import com.inttra.mercury.providers.common.model.status.TransitionResult;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.validation.ValidationException;
import javax.ws.rs.NotFoundException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static com.inttra.mercury.connections.service.Utils.validateLoggedInUserForAccess;

@Slf4j
@NoArgsConstructor
@AllArgsConstructor // All args constructor for testing only
public abstract class ProviderInvocationService {

    @Inject
    private ProviderInvocationDao dao;

    @Inject
    private ProviderConfigurationService configurationService;

    @Inject
    private NetworkParticipantReadService networkParticipantReadService;

    /**
     *  Provider Invocation Implementation
     *      1. Standard Validations.
     *      2. Preprocessing (Provider Specific -  Validations etc)
     *      3. Persisting to DB (Status Initiated)
     *      4. Provider Specific Processing - Actual Submission to Provider
     *      5. Post Processing (Provider Specific - Status/Response updates)
     *      6. Return updated results.
     * @param providerInvocation
     * @param inttraPrincipal
     * @return
     */
    public ProviderInvocation process(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        log.info("Provider Invocation Stated.");
        processStandardValidations(inttraPrincipal, providerInvocation);

        log.info("Provider Invocation Pre-process.");
        preProcess(inttraPrincipal, providerInvocation);

        log.info("Provider Invocation - Persistence");
        saveProviderInvocation(inttraPrincipal, providerInvocation);

        log.info("Provider Invocation Provider specific processing.");
        providerSpecificProcess(inttraPrincipal, providerInvocation);

        log.info("Provider Invocation post processing");
        postProcess(inttraPrincipal, providerInvocation);

        return getProviderInvocation(providerInvocation.getId());
    }

    protected abstract void preProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation);

    protected abstract void providerSpecificProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation);

    protected abstract void postProcess(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation);

    protected abstract List<Status> getProviderSpecificStatus();

    /**
     * Persist provider invocation in DB
     * @param providerInvocation
     */
    private void saveProviderInvocation(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        providerInvocation.setCreatedBy(inttraPrincipal.getId());
        providerInvocation.setLastModifiedBy(inttraPrincipal.getId());
        providerInvocation.setActive(true);
        dao.insertProviderInvocation(providerInvocation);
    }


    /**
     * Process Standard Validations on ProviderInvocation object.
     * @param providerInvocation
     */
    private void processStandardValidations(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {

        // Validates parent child relation-ship
        validateLoggedInUserForAccess(inttraPrincipal, providerInvocation.getRequestorNetworkParticipantId(),
                () -> networkParticipantReadService.getChildrenNetworkParticipantIds(inttraPrincipal.getNetworkParticipantId()));

        // validate State transition
        Status toStatus = getProviderStatusFromValue(providerInvocation.getStatus());
        List<ProviderInvocation> providerInvocationListFromDB = getProviderInvocationByPartnership(providerInvocation.getProviderType(),
                providerInvocation.getProviderNetworkParticipantId(),
                providerInvocation.getRequestorNetworkParticipantId());

        if(providerInvocationListFromDB == null || providerInvocationListFromDB.isEmpty()) {
            validateStateTransition(getNoneStatus(), toStatus);
        }
        else {
            providerInvocationListFromDB.stream().forEach(providerInvocationFromDB -> {
                validateStateTransition(getProviderStatusFromValue(providerInvocationFromDB.getStatus(), getNoneStatus()), toStatus);
            });
        }
    }

    protected void validateStateTransition(Status fromStatus, Status toStatus) {
        Transition transition = new Transition(Optional.of(fromStatus), toStatus);
        TransitionResult transitionResult = getStatusTransitionMap().getOrDefault(transition, null);

        if(transitionResult == null) {
            throw new ValidationException(String.format("State transition not allowed from %s to %s", fromStatus.getDisplayValue(), toStatus.getDisplayValue()));
        }
        else {
            transitionResult.calcStatus();
        }
     }

     public Status getProviderStatusFromValue(String value, Status defaultStatus) {
        return getProviderSpecificStatus().stream().filter(status -> value.equalsIgnoreCase(status.name())).findFirst().orElse(defaultStatus);
     }

    private Status getProviderStatusFromValue(String value) {
        return getProviderSpecificStatus().stream().filter(status -> value.equalsIgnoreCase(status.name()))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Invalid Status provided :" + value));
    }

    protected ProviderInvocation getProviderInvocation(int id) {
        ProviderInvocation result = dao.getProviderInvocationById(id);
        if(result != null) {
            result.setStatusDisplayValue(getProviderStatusFromValue(result.getStatus(), getNoneStatus()).getDisplayValue());
        }
        return result;
    }

    protected void updateResponse(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        ProviderInvocation invocationFromDB = getProviderInvocation(providerInvocation.getId());
        if(invocationFromDB == null) {
            throw new NotFoundException("Invocation Details not found for Id: " + providerInvocation.getId());
        }
        providerInvocation.setLastModifiedBy(inttraPrincipal.getId());
        dao.updateProviderInvocationResponse(providerInvocation);
    }

    protected void updateInvocationStatus(InttraPrincipal inttraPrincipal, ProviderInvocation providerInvocation) {
        providerInvocation.setLastModifiedBy(inttraPrincipal.getId());
        dao.updateProviderInvocationStatus(providerInvocation);
    }

    protected List<ProviderInvocation> getProviderInvocationByPartnership(ProviderType providerType,
                                                        int providerNetworkParticipantId,
                                                        int requestorNetworkParticipantId) {
        return dao.getProviderInvocationByPartnership(providerType, providerNetworkParticipantId, requestorNetworkParticipantId);
    }

    protected Map<String, Object> getProviderConfigurationByProviderId(ProviderType providerType, int providerNetworkParticipantId) {
        return configurationService.getProviderConfigurationByProviderId(providerType, providerNetworkParticipantId);
    }

    protected Optional<NetworkParticipant> getNetworkParticipantById(int networkParticipantId) {
        return networkParticipantReadService.getNetworkParticipantById(networkParticipantId);
    }

    protected Optional<NetworkParticipant> getNetworkParticipantByINTTRACompanyId(int inttraCompanyId) {
        return networkParticipantReadService.getNetworkParticipantByINTTRACompanyId(inttraCompanyId);
    }

    protected abstract Map<Transition, TransitionResult> getStatusTransitionMap();

    protected abstract Status getNoneStatus();
}
