package com.inttra.mercury.visibility.inbound.service;

import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.persistence.oracle.ContainerEventSubscriptionDao;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.validation.ValidationException;
import java.util.List;

@Slf4j
public class ContainerEventMigrationService {

    private final NetworkParticipantService networkParticipantService;
    private final ContainerEventSubscriptionDao containerEventSubscriptionDao;

    @Inject
    public ContainerEventMigrationService(NetworkParticipantService networkParticipantService,
                                          ContainerEventSubscriptionDao containerEventSubscriptionDao) {
        this.networkParticipantService = networkParticipantService;
        this.containerEventSubscriptionDao = containerEventSubscriptionDao;
    }

    /**
     * Migrates T&T Configuration from Core to Network Service, for the provided INTTRA Company ID
     * - Validated INTTRA Company ID in Network Service, throws ValidationException if not found
     * - Collects Core T&T configuration, throws ValidationException if not found
     * - Finds Matching IP (EDI ID and FTP ID) from Core in Network Service, adds if not found
     * - Finds IPF in Network Service (Core T&T Format for given IP), adds if not found
     * - Finds Subscription for given customer, adds if not found, update if found
     * @param inttraCompanyId INTTRA Company ID to be migrated
     * @param userAccessToken User's access token
     * @throws ValidationException Thrown when invalid information is provided
     */

    public void migrateCustomerToNetworkServices(Integer inttraCompanyId, String userAccessToken) throws ValidationException {
        NetworkParticipant networkParticipant = validateInttraCompanyId(inttraCompanyId);
        List<CoreContainerEventSubscription> coreCoreContainerEventSubscriptions = getCoreContainerEventSubscriptions(inttraCompanyId);

    }

    private NetworkParticipant validateInttraCompanyId(Integer inttraCompanyId) throws ValidationException {
        if (inttraCompanyId == null) {
            throw new ValidationException("INTTRA Company Id is required");
        }
        return networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString())
                .orElseThrow(() -> new ValidationException(String.format("INTTRA Company ID '%s' was not found as a Network Participant", inttraCompanyId)));
    }

    private List<CoreContainerEventSubscription> getCoreContainerEventSubscriptions(Integer inttraCompanyId) {
        List<CoreContainerEventSubscription> coreContainerEventSubscriptions = containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
        if (coreContainerEventSubscriptions == null || coreContainerEventSubscriptions.isEmpty()) {
            throw new ValidationException(String.format("Did not find any active Container Event Subscriptions for INTTRA Company ID %s in Core", inttraCompanyId));
        }
        return coreContainerEventSubscriptions;
    }

}
