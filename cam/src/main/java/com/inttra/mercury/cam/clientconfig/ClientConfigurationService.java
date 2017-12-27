package com.inttra.mercury.cam.clientconfig;


import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.AuditService;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;

import java.util.Optional;

public class ClientConfigurationService {

    ClientConfigurationDao clientConfigurationDao;
    NetworkParticipantServiceClient networkParticipantServiceClient;
    AuditService auditService;

    @Inject
    public ClientConfigurationService(final ClientConfigurationDao clientConfigurationDao,
                                      final NetworkParticipantServiceClient networkParticipantServiceClient,
                                      final AuditService auditService) {
        this.clientConfigurationDao = clientConfigurationDao;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.auditService = auditService;
    }

    public Optional<ClientConfiguration> get(int inttraCompanyId) {
        try {
            int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
            return clientConfigurationDao.findOne(globalParticipantId);
        } catch (NetworkParticipantNotFoundException e) {
            return Optional.empty();
        }
    }

    public ClientConfiguration save(InttraPrincipal inttraPrincipal, ClientConfiguration clientConfiguration) {
        int globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraPrincipal.getCompanyId());

        clientConfiguration.setGlobalParticipantId(globalParticipantId);
        auditService.generateAudit(clientConfiguration, inttraPrincipal.getName());
        return clientConfigurationDao.save(clientConfiguration);
    }
}
