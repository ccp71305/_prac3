package com.inttra.mercury.providers.common.service;

import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.providers.common.model.ProviderInvocation;
import com.inttra.mercury.providers.common.model.ProviderType;
import com.inttra.mercury.providers.common.model.RequestType;
import com.inttra.mercury.providers.common.persistance.ProviderInvocationDao;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.NotFoundException;
import java.util.List;

@Slf4j
@NoArgsConstructor
@AllArgsConstructor // All args constructor for testing only
public abstract class ProviderInvocationService {

    @Inject
    private ProviderInvocationDao dao;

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
        processStandardValidations(providerInvocation);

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

    protected abstract List<String> getProviderSpecificStatus();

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
    private void processStandardValidations(ProviderInvocation providerInvocation) {


    }

    private ProviderInvocation getProviderInvocation(int id) {
        return dao.getProviderInvocationById(id);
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

    protected ProviderInvocation findProviderInvocation(ProviderType providerType,
                                                        int providerNetworkParticipantId,
                                                        int requestorNetworkParticipantId,
                                                        RequestType requestType,
                                                        String status) {
        return dao.findProviderInvocation(providerType, providerNetworkParticipantId, requestorNetworkParticipantId, requestType, status);
    }
}
