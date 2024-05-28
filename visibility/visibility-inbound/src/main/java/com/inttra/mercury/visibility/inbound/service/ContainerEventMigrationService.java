package com.inttra.mercury.visibility.inbound.service;

import com.google.common.base.Strings;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfileAttribute;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.ModuleType;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ActionType;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.ConditionOperator;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.processor.exception.ProcessingException;
import com.inttra.mercury.visibility.inbound.model.ContainerEventMigrationDetail;
import com.inttra.mercury.visibility.inbound.model.ContainerEventMigrationStatus;
import com.inttra.mercury.visibility.inbound.model.ContainerEventRollbackRequest;
import com.inttra.mercury.visibility.inbound.model.core.CoreContainerEventSubscription;
import com.inttra.mercury.visibility.inbound.model.core.CoreToNetworkServicesFormat;
import com.inttra.mercury.visibility.inbound.model.core.NetworkServicesPreferenceToCoreServiceAttribute;
import com.inttra.mercury.visibility.inbound.model.core.NetworkServicesToCoreReferenceName;
import com.inttra.mercury.visibility.inbound.networkservices.integrationprofile.IntegrationProfileClient;
import com.inttra.mercury.visibility.inbound.networkservices.integrationprofileformat.IntegrationProfileFormatClient;
import com.inttra.mercury.visibility.inbound.networkservices.subscription.SubscriptionClient;
import com.inttra.mercury.visibility.inbound.persistence.oracle.ContainerEventSubscriptionDao;
import jakarta.inject.Inject;
import jakarta.validation.ValidationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

@Slf4j
public class ContainerEventMigrationService {

    private final NetworkParticipantService networkParticipantService;
    private final ContainerEventSubscriptionDao containerEventSubscriptionDao;
    private final IntegrationProfileClient integrationProfileClient;
    private final IntegrationProfileFormatClient integrationProfileFormatClient;
    private final SubscriptionClient subscriptionClient;

    @Inject
    public ContainerEventMigrationService(NetworkParticipantService networkParticipantService,
                                          ContainerEventSubscriptionDao containerEventSubscriptionDao,
                                          IntegrationProfileClient integrationProfileClient,
                                          IntegrationProfileFormatClient integrationProfileFormatClient,
                                          SubscriptionClient subscriptionClient) {
        this.networkParticipantService = networkParticipantService;
        this.containerEventSubscriptionDao = containerEventSubscriptionDao;
        this.integrationProfileClient = integrationProfileClient;
        this.integrationProfileFormatClient = integrationProfileFormatClient;
        this.subscriptionClient = subscriptionClient;
    }

    /**
     * Migrates T&T Configuration from Core to Network Services, for the provided INTTRA Company ID
     * - Validated INTTRA Company ID in Network Service, throws ValidationException if not found
     * - Collects Core T&T configuration, throws ValidationException if not found
     * - Finds Matching IP (EDI ID and FTP ID) from Core in Network Service, adds if not found
     * - Finds IPF in Network Service (Core T&T Format for given IP), adds if not found
     * - Finds Subscription for given customer, adds if not found, update if found
     * - Deactivates Core T&T subscription
     * @param inttraCompanyId INTTRA Company ID to be migrated
     * @param userAccessToken User's access token
     * @return ContainerEventMigrationStatus Status of all T&T core subscriptions for this INTTRA Company Id
     * @throws ValidationException Thrown when invalid information is provided
     */
    public ContainerEventMigrationStatus migrateCustomerToNetworkServices(Integer inttraCompanyId,
                                                                          String userAccessToken) throws ValidationException {
        if (Strings.isNullOrEmpty(userAccessToken)) {
            throw new ValidationException("User token must be provided");
        }
        NetworkParticipant networkParticipant = validateInttraCompanyId(inttraCompanyId);
        List<CoreContainerEventSubscription> coreCoreContainerEventSubscriptions = getActiveCoreContainerEventSubscriptions(inttraCompanyId);
        List<ContainerEventMigrationDetail> containerEventMigrationDetails = coreCoreContainerEventSubscriptions
                .stream()
                .map(containerEventSubscription -> migrate(
                        inttraCompanyId, networkParticipant, containerEventSubscription, userAccessToken))
                .collect(Collectors.toList());
        boolean hasFailures = containerEventMigrationDetails.parallelStream().anyMatch(detail -> !detail.getDetailSuccessFulMigrationStatus());
        log.info("INTTRA Company Id: {} - migration status: {}", inttraCompanyId, !hasFailures);
        return ContainerEventMigrationStatus.builder()
                .inttraCompanyId(inttraCompanyId)
                .networkParticipant(networkParticipant)
                .containerEventMigrationDetails(containerEventMigrationDetails)
                .migrationStatusDescription((hasFailures)
                                ? "Failures occurred during migration. Please review details carefully"
                                : "All Core T&T subscriptions were migrated to Network Services")
                .successFulMigrationStatus(!hasFailures)
                .build();
    }

    private NetworkParticipant validateInttraCompanyId(Integer inttraCompanyId) throws ValidationException {
        if (inttraCompanyId == null) {
            throw new ValidationException("INTTRA Company Id is required");
        }
        return networkParticipantService.getByInttraCompanyId(inttraCompanyId.toString())
                .orElseThrow(() -> new ValidationException(String.format("INTTRA Company ID '%s' was not found as a Network Participant", inttraCompanyId)));
    }

    private List<CoreContainerEventSubscription> getActiveCoreContainerEventSubscriptions(Integer inttraCompanyId) {
        List<CoreContainerEventSubscription> coreContainerEventSubscriptions = containerEventSubscriptionDao.getActiveSubscriptionsByInttraCompanyId(inttraCompanyId);
        if (coreContainerEventSubscriptions == null || coreContainerEventSubscriptions.isEmpty()) {
            throw new ValidationException(String.format("Did not find any active Container Event Subscriptions for INTTRA Company ID %s in Core", inttraCompanyId));
        }
        return coreContainerEventSubscriptions;
    }

    private ContainerEventMigrationDetail migrate(Integer inttraCompanyId,
                                                  NetworkParticipant networkParticipant,
                                                  CoreContainerEventSubscription coreContainerEventSubscription,
                                                  String userAccessToken) {
        ContainerEventMigrationDetail containerEventMigrationDetail = ContainerEventMigrationDetail.builder()
                .coreContainerEventSubscription(coreContainerEventSubscription)
                .build();
        try {
            getOrCreateIntegrationProfile(networkParticipant.getId(), containerEventMigrationDetail, userAccessToken);
            getOrCreateIntegrationProfileFormat(containerEventMigrationDetail, userAccessToken);
            getCoreContainerEventSubscriptionPreferences(containerEventMigrationDetail);
            updateOrCreateNetworkServicesSubscription(inttraCompanyId,
                    networkParticipant.getName(),
                    containerEventMigrationDetail,
                    userAccessToken);
            deactivateCoreSubscription(containerEventMigrationDetail);
            containerEventMigrationDetail.setDetailMigrationStatusDescription(String.format("Successfully migrated Subscription Transporter Id %s for INTTRA Company Id %s to Network Services",
                    coreContainerEventSubscription.getSubscriptionTransporterId(),
                    inttraCompanyId));
            containerEventMigrationDetail.setDetailSuccessFulMigrationStatus(true);
        } catch (Exception e) {
            String message = String.format("Failed to migrated Subscription Transporter Id %s for INTTRA Company Id %s to Network Services due to %s",
                    coreContainerEventSubscription.getSubscriptionTransporterId(),
                    inttraCompanyId,
                    e.getMessage());
            containerEventMigrationDetail.setDetailMigrationStatusDescription(message);
            containerEventMigrationDetail.setDetailSuccessFulMigrationStatus(false);
            log.error("Failed migration: {}", message, e);
        }
        return containerEventMigrationDetail;
    }

    private void getOrCreateIntegrationProfile(Integer networkParticipantId,
                                               ContainerEventMigrationDetail containerEventMigrationDetail,
                                               String userAccessToken) {
        String ediId = containerEventMigrationDetail.getCoreContainerEventSubscription().getEdiId();
        String ftpId = containerEventMigrationDetail.getCoreContainerEventSubscription().getFtpId();

        IntegrationProfile integrationProfile = integrationProfileClient.getIntegrationProfile(
                ediId,
                ftpId,
                IntegrationProfileClient.IP_STATUS.Active,
                userAccessToken);

        if (integrationProfile == null) {
            log.info("Did not find an Integration Profile for EDI ID: '{}', FTP ID: '{}' Status: '{}'", ediId, ftpId, IntegrationProfileClient.IP_STATUS.Active);
            String inttraTpId = containerEventMigrationDetail.getCoreContainerEventSubscription().getInttraTpId().toString();
            String tpCode = containerEventMigrationDetail.getCoreContainerEventSubscription().getTpCode();
            String tpName = containerEventMigrationDetail.getCoreContainerEventSubscription().getInttraTpName();

            integrationProfile = new IntegrationProfile();
            integrationProfile.setName(tpName);
            integrationProfile.setNetworkParticipantId(networkParticipantId);
            integrationProfile.setStatus(IntegrationProfileClient.IP_STATUS.Active.name());
            integrationProfile.setIntegrationProfileAttributes(List.of(
                    IntegrationProfileAttribute.builder()
                            .code(IntegrationProfileClient.IP_ATTRIBUTES.inttraTPId.name())
                            .value(inttraTpId)
                            .build(),
                    IntegrationProfileAttribute.builder()
                            .code(IntegrationProfileClient.IP_ATTRIBUTES.mftId.name())
                            .value(ftpId)
                            .build(),
                    IntegrationProfileAttribute.builder()
                            .code(IntegrationProfileClient.IP_ATTRIBUTES.ediId.name())
                            .value(ediId)
                            .build(),
                    IntegrationProfileAttribute.builder()
                            .code(IntegrationProfileClient.IP_ATTRIBUTES.tpCode.name())
                            .value(tpCode)
                            .build()
            ));
            integrationProfile = integrationProfileClient.createIntegrationProfile(
                    integrationProfile,
                    userAccessToken);
            log.info("Created Integration Profile Id: {}, for EDI ID: '{}', FTP ID: '{}' Status: '{}'",
                    integrationProfile.getIntegrationProfileId(), ediId, ftpId, IntegrationProfileClient.IP_STATUS.Active);
        } else {
            log.info("Found Integration Profile Id: {}, for EDI ID: '{}', FTP ID: '{}' Status: '{}'",
                    integrationProfile.getIntegrationProfileId(), ediId, ftpId, IntegrationProfileClient.IP_STATUS.Active);
        }
        containerEventMigrationDetail.setIntegrationProfile(integrationProfile);
    }

    private void getOrCreateIntegrationProfileFormat(ContainerEventMigrationDetail containerEventMigrationDetail,
                                                     String userAccessToken) {
        Integer integrationProfileId = containerEventMigrationDetail.getIntegrationProfile().getIntegrationProfileId();
        Integer formatId = CoreToNetworkServicesFormat.getNetworkServicesFormatIdByCoreFormatCode(containerEventMigrationDetail.
                getCoreContainerEventSubscription().getFormatCode());
        IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatClient.getIntegrationProfileFormat(
                integrationProfileId, formatId, true, userAccessToken);
        if (integrationProfileFormat == null) {
            log.info("Did not find an Integration Profile Format for Integration Profile Id: '{}', Format Id: '{}' Status: '{}'",
                    integrationProfileId, formatId, Boolean.TRUE);
            integrationProfileFormat = new IntegrationProfileFormat();
            integrationProfileFormat.setIntegrationProfileId(integrationProfileId);
            integrationProfileFormat.setFormatId(formatId);
            integrationProfileFormat.setArchiveFormatType("315_IFTSTA");
            integrationProfileFormat.setTransformer(containerEventMigrationDetail.getCoreContainerEventSubscription().getFormatCode());
            integrationProfileFormat.setActive(true);
            integrationProfileFormat.setIntegrationProfileFormatAttributes(List.of(
                    IntegrationProfileFormatAttribute.builder()
                            .code(IntegrationProfileFormatClient.IPF_ATTRIBUTES.transactionsPerFile.name())
                            .value(containerEventMigrationDetail.getCoreContainerEventSubscription().getOutboundBatchSize())
                            .build(),
                    IntegrationProfileFormatAttribute.builder()
                            .code(IntegrationProfileFormatClient.IPF_ATTRIBUTES.timeLimitInMinutes.name())
                            .value(containerEventMigrationDetail.getCoreContainerEventSubscription().getOutboundTimeInterval())
                            .build(),
                    IntegrationProfileFormatAttribute.builder()
                            .code(IntegrationProfileFormatClient.IPF_ATTRIBUTES.fileArchivePath.name())
                            .value("customers/[mftId]/outbound_archive/315_IFTSTA/[YYYYMMDD]/")
                            .build(),
                    IntegrationProfileFormatAttribute.builder()
                            .code(IntegrationProfileFormatClient.IPF_ATTRIBUTES.fileDeliveryPath.name())
                            .value("customers/[mftId]/outbound/")
                            .build(),
                    IntegrationProfileFormatAttribute.builder()
                            .code(IntegrationProfileFormatClient.IPF_ATTRIBUTES.fileNamePattern.name())
                            .value("[randomSequence]_[gmtDateTime]_[randomSequence1]")
                            .build(),
                    IntegrationProfileFormatAttribute.builder()
                            .code(IntegrationProfileFormatClient.IPF_ATTRIBUTES.fileNameSuffix.name())
                            .value((formatId == 53) ? "xml" : "txt")
                            .build(),
                    IntegrationProfileFormatAttribute.builder()
                            .code(IntegrationProfileFormatClient.IPF_ATTRIBUTES.senderEDIId.name())
                            .value("INTTRA")
                            .build(),
                    IntegrationProfileFormatAttribute.builder()
                            .code(IntegrationProfileFormatClient.IPF_ATTRIBUTES.receiverEDIId.name())
                            .value(containerEventMigrationDetail.getIntegrationProfile().getEDIId())
                            .build()
            ));
            integrationProfileFormat = integrationProfileFormatClient.createIntegrationProfileFormat(integrationProfileFormat, userAccessToken);
            log.info("Created Integration Profile Format Id: {}, for Integration Profile Id: '{}', Format Id: '{}' Status: '{}'",
                    integrationProfileFormat.getIntegrationProfileFormatId(), integrationProfileId, formatId, Boolean.TRUE);
        } else {
            log.info("Found Integration Profile Format Id: {}, for Integration Profile Id: '{}', Format Id: '{}' Status: '{}'",
                    integrationProfileFormat.getIntegrationProfileFormatId(), integrationProfileId, formatId, Boolean.TRUE);
        }
        containerEventMigrationDetail.setIntegrationProfileFormat(integrationProfileFormat);
    }

    private void getCoreContainerEventSubscriptionPreferences(ContainerEventMigrationDetail containerEventMigrationDetail) {
        Integer serviceSubscriptionId =  containerEventMigrationDetail.getCoreContainerEventSubscription().getServiceSubscriptionId();
        containerEventMigrationDetail.setCoreContainerEventPreferences(containerEventSubscriptionDao.getAllSubscriptionPreferences(serviceSubscriptionId));
    }

    private void updateOrCreateNetworkServicesSubscription(Integer inttraCompanyId,
                                                           String networkParticipantName,
                                                           ContainerEventMigrationDetail containerEventMigrationDetail,
                                                           String userAccessToken) {
        Subscription subscription = subscriptionClient.getFirstActiveSubscription(inttraCompanyId.toString(), userAccessToken);
        if (subscription == null) {
            log.info("Did not find a Subscription for INTTRA Company ID '{}'", inttraCompanyId);
            subscription = Subscription.builder()
                    .inttraCompanyId(inttraCompanyId)
                    .moduleType(ModuleType.ContainerEvent.name())
                    .name(networkParticipantName)
                    .contextCode("publishContainerEvent")
                    .priority(9999)
                    .conditionOperator(ConditionOperator.AND)
                    .build();
            log.info("Created (but not persisted) Subscription for INTTRA Company ID '{}'", inttraCompanyId);
        } else {
            log.info("Found Subscription Key '{}' for INTTRA Company ID '{}'", subscription.getHashKey(), inttraCompanyId);
        }
        addIntegrationProfileFormatToSubscription(subscription, containerEventMigrationDetail.getIntegrationProfileFormat());
        addPreferencesToSubscription(subscription, containerEventMigrationDetail.getCoreContainerEventPreferences());
        subscription = subscriptionClient.createOrUpdateSubscription(subscription, userAccessToken);
        containerEventMigrationDetail.setSubscription(subscription);
    }

    private void addIntegrationProfileFormatToSubscription(Subscription subscription,
                                                           IntegrationProfileFormat integrationProfileFormat) {
        String integrationProfileFormatId = String.valueOf(integrationProfileFormat.getIntegrationProfileFormatId());
        List<Action> actions = Objects.requireNonNullElse(subscription.getActions(), new ArrayList<>());
        boolean notFound = actions.stream()
                .filter(action -> ActionType.EDI == action.getActionType())
                .filter(action -> !Strings.isNullOrEmpty(action.getRefId()))
                .noneMatch(action -> action.getRefId().equalsIgnoreCase(integrationProfileFormatId));
        if (notFound) {
            actions.add(Action.builder()
                    .actionType(ActionType.EDI)
                    .refId(integrationProfileFormatId)
                    .build()
            );
            subscription.setActions(actions);
            log.info("Added Integration Profile Id {} to Subscription Key {}", integrationProfileFormatId, subscription.getHashKey());
        }
    }

    private void addPreferencesToSubscription(Subscription subscription,
                                              Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> corePreferences) {
        Map<String, String> newSubscriptionPreferences = convertCoreToSubscriptionPreferences(corePreferences);
        Map<String, String> currentSubscriptionPreferences = Objects.requireNonNullElse(subscription.getPreferences(), new HashMap<>());
        currentSubscriptionPreferences.putAll(newSubscriptionPreferences);
        subscription.setPreferences(currentSubscriptionPreferences);
        log.info("Added Subscription preferences {} to Subscription Key {}", newSubscriptionPreferences, subscription.getHashKey());
    }

    private Map<String, String> convertCoreToSubscriptionPreferences(Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> corePreferences) {
        try {
            Map<String, String> awsPreferences = new HashMap<>();
            addBooleanPreference(NetworkServicesPreferenceToCoreServiceAttribute.sendOnlyInttraBooking, corePreferences, awsPreferences);
            addBooleanPreference(NetworkServicesPreferenceToCoreServiceAttribute.isoContainerCodeToGroupCode, corePreferences, awsPreferences);
            addBooleanPreference(NetworkServicesPreferenceToCoreServiceAttribute.includeSealNumbers, corePreferences, awsPreferences);
            addReferencePreference(corePreferences, awsPreferences);
            addCarrierExcludePreference(corePreferences, awsPreferences);
            return awsPreferences;
        } catch (Exception e) {
            throw new WebApplicationException(String.format("Failed to retrieve convert  Core Preferences to AWS Preferences - %s", e.getMessage()), e, Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private void addBooleanPreference(NetworkServicesPreferenceToCoreServiceAttribute attributeToBeAdded,
                                      Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> corePreferences,
                                      Map<String, String> subscriptionPreferences) {
        if (corePreferences != null &&
                !corePreferences.isEmpty() &&
                corePreferences.get(attributeToBeAdded) != null &&
                !corePreferences.get(attributeToBeAdded).isEmpty() &&
                !Strings.isNullOrEmpty(corePreferences.get(attributeToBeAdded).get(0))) {
            String coreValue = corePreferences.get(attributeToBeAdded).get(0);
            if (coreValue.equalsIgnoreCase("0")) {
                subscriptionPreferences.put(attributeToBeAdded.name(), Boolean.FALSE.toString());
            } else if (coreValue.equalsIgnoreCase("1")) {
                subscriptionPreferences.put(attributeToBeAdded.name(), Boolean.TRUE.toString());
            } else {
                log.warn("Did not add subscription preference '{}'. Core Preference value is '{}", attributeToBeAdded, coreValue);
            }
        }
    }

    private void addReferencePreference(Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> corePreferences,
                                        Map<String, String> subscriptionPreferences) {
        NetworkServicesPreferenceToCoreServiceAttribute subscriptionPreference = NetworkServicesPreferenceToCoreServiceAttribute.includeTransactionReferences;
        if (corePreferences != null &&
                !corePreferences.isEmpty() &&
                corePreferences.get(subscriptionPreference) != null &&
                !corePreferences.get(subscriptionPreference).isEmpty()) {
            String subscriptionPreferenceValue = corePreferences.get(subscriptionPreference)
                    .stream()
                    .map(NetworkServicesToCoreReferenceName::getNetworkServicesReferenceName)
                    .collect(Collectors.joining(","));
            subscriptionPreferences.put(subscriptionPreference.name(), subscriptionPreferenceValue);
        }
    }

    private void addCarrierExcludePreference(Map<NetworkServicesPreferenceToCoreServiceAttribute, List<String>> corePreferences,
                                             Map<String, String> subscriptionPreferences) {
        NetworkServicesPreferenceToCoreServiceAttribute subscriptionPreference = NetworkServicesPreferenceToCoreServiceAttribute.excludedCarrierList;
        if (corePreferences != null &&
                !corePreferences.isEmpty() &&
                corePreferences.get(subscriptionPreference) != null &&
                !corePreferences.get(subscriptionPreference).isEmpty()) {
            String subscriptionPreferenceValue = corePreferences.get(subscriptionPreference)
                    .stream()
                    .filter(carrierInttraCompanyId -> !Strings.isNullOrEmpty(carrierInttraCompanyId))
                    .map(carrierInttraCompanyId -> {
                        try {
                            Optional<NetworkParticipant> networkParticipant = networkParticipantService.getByInttraCompanyId(carrierInttraCompanyId);
                            if (networkParticipant.isPresent()) {
                                return networkParticipant.get().getScacCode();
                            }
                            log.warn("Did not a Network Participant for INTTRA Company ID {}", carrierInttraCompanyId);
                        } catch (Exception e) {
                            log.warn("Failed to retrieve Network Participant for INTTRA Company ID {}", carrierInttraCompanyId, e);
                        }
                        return null;
                    })
                    .filter(Objects::nonNull)
                    .collect(Collectors.joining(","));
            subscriptionPreferences.put(subscriptionPreference.name(), subscriptionPreferenceValue);
        }
    }

    private void deactivateCoreSubscription(ContainerEventMigrationDetail containerEventMigrationDetail) throws ProcessingException {
        Integer subscriptionTransporterId = containerEventMigrationDetail.getCoreContainerEventSubscription().getSubscriptionTransporterId();
        if (!containerEventSubscriptionDao.disableSubscription(subscriptionTransporterId)) {
            throw new ProcessingException(String.format("Core Container Event Subscription was NOT disabled for Subscription Transporter Id %s", subscriptionTransporterId));
        }
    }

    /**
     * Rollback the migration of Core T&T Configuration from into Network Services
     * - Validated INTTRA Company ID in Network Service, throws ValidationException if not found
     * - Validates corSubscriptionTransporterIds, throws ValidationException if not found
     * - Validates Subscription Hash Key, throws ValidationException if not found
     * - Deactivates Network Services Subscription
     * - Re-actives each corSubscriptionTransporterId
     * @param containerEventRollbackRequest INTTRA Company ID to be migrated
     * @param userAccessToken User's access token
     * @throws ValidationException Thrown when invalid information is provided
     */
    public ContainerEventMigrationStatus rollbackMigratedCustomerFromNetworkServices(ContainerEventRollbackRequest containerEventRollbackRequest,
                                                                                     String userAccessToken) throws ValidationException {
        if (Strings.isNullOrEmpty(userAccessToken)) {
            throw new ValidationException("User token must be provided");
        } else if (containerEventRollbackRequest == null) {
            throw new ValidationException("Rollback request must be provided");
        }

        NetworkParticipant networkParticipant = validateInttraCompanyId(containerEventRollbackRequest.getInttraCompanyId());
        Subscription subscription = getSubscription(containerEventRollbackRequest.getSubscriptionHashKey(), userAccessToken);
        List<CoreContainerEventSubscription> coreCoreContainerEventSubscriptions = getCoreContainerEventSubscriptions(containerEventRollbackRequest.getCoreSubscriptionTransporterIds());
        List<ContainerEventMigrationDetail> containerEventMigrationDetails = coreCoreContainerEventSubscriptions
                .stream()
                .map(coreContainerEventSubscription -> {
                    ContainerEventMigrationDetail containerEventMigrationDetail = rollback(networkParticipant, coreContainerEventSubscription);
                    containerEventMigrationDetail.setSubscription(subscription);
                    return containerEventMigrationDetail;
                })
                .collect(Collectors.toList());

        ContainerEventMigrationStatus containerEventMigrationStatus = ContainerEventMigrationStatus.builder()
                .inttraCompanyId(containerEventRollbackRequest.getInttraCompanyId())
                .networkParticipant(networkParticipant)
                .containerEventMigrationDetails(containerEventMigrationDetails)
                .build();

        boolean hasFailures = containerEventMigrationDetails.parallelStream().anyMatch(detail -> !detail.getDetailSuccessFulMigrationStatus());
        if (hasFailures) {
            containerEventMigrationStatus.setMigrationStatusDescription("Failures occurred during rollback. Please review details carefully");
            containerEventMigrationStatus.setSuccessFulMigrationStatus(false);
        } else {
            //Only disable Subscription if all Core Subscription Transporter Ids were rolled back
            try {
                subscriptionClient.disableSubscription(subscription.getHashKey(), userAccessToken);
                containerEventMigrationStatus.setMigrationStatusDescription("Successfully enabled Core T&T subscriptions and disable Subscription Hash Key: " + containerEventRollbackRequest.getSubscriptionHashKey());
                containerEventMigrationStatus.setSuccessFulMigrationStatus(true);
            } catch (Exception e) {
                log.error("Could not disable Subscription Key {}", subscription.getHashKey(), e);
                containerEventMigrationStatus.setMigrationStatusDescription("Successfully enabled Core T&T subscriptions BUT DID NOT disable Subscription Hash Key: " + containerEventRollbackRequest.getSubscriptionHashKey());
                containerEventMigrationStatus.setSuccessFulMigrationStatus(false);
            }
        }
        return containerEventMigrationStatus;
    }

    private List<CoreContainerEventSubscription> getCoreContainerEventSubscriptions(List<Integer> coreSubscriptionTransporterIds) {
        if (coreSubscriptionTransporterIds == null || coreSubscriptionTransporterIds.isEmpty()) {
            throw new ValidationException("Core Subscription Transporter Ids must be provided");
        }

        List<CoreContainerEventSubscription> coreContainerEventSubscriptions = new ArrayList<>();
        for(Integer coreSubscriptionTransporterId : coreSubscriptionTransporterIds) {
            CoreContainerEventSubscription coreContainerEventSubscription = containerEventSubscriptionDao.getSubscriptionsBySubscriptionTransportId(coreSubscriptionTransporterId);
            if (coreContainerEventSubscription == null) {
                throw new ValidationException("Did not find Core T&T Subscription for Subscription Transporter Id" + coreSubscriptionTransporterId);
            }
            coreContainerEventSubscriptions.add(coreContainerEventSubscription);
        }
        return coreContainerEventSubscriptions;
    }

    private Subscription getSubscription(String hashKey, String userAccessToken) throws ValidationException {
        return subscriptionClient.getSubscriptionByHashKey(hashKey, userAccessToken)
                .orElseThrow(() -> new ValidationException("Could not find Network Services Subscription for Hash Key " + hashKey));
    }

    private ContainerEventMigrationDetail rollback(NetworkParticipant networkParticipant,
                                                  CoreContainerEventSubscription coreContainerEventSubscription) {
        ContainerEventMigrationDetail containerEventMigrationDetail = ContainerEventMigrationDetail.builder()
                .coreContainerEventSubscription(coreContainerEventSubscription)
                .build();
        Integer coreSubscriptionTransporterId = coreContainerEventSubscription.getSubscriptionTransporterId();
        try {
            if (!containerEventSubscriptionDao.enableSubscription(coreSubscriptionTransporterId)) {
                throw new ProcessingException(String.format("Core Container Event Subscription was NOT enabled for Subscription Transporter Id %s", coreSubscriptionTransporterId));
            }
            containerEventMigrationDetail.setDetailMigrationStatusDescription(String.format("Successfully rolled back Subscription Transporter Id %s for INTTRA Company Id %s to Network Services",
                    coreContainerEventSubscription.getSubscriptionTransporterId(),
                    networkParticipant.getInttraCompanyId()));
            containerEventMigrationDetail.setDetailSuccessFulMigrationStatus(true);
        } catch (Exception e) {
            String message = String.format("Failed to rollback Subscription Transporter Id %s for INTTRA Company Id %s in Core due to %s",
                    coreContainerEventSubscription.getSubscriptionTransporterId(),
                    networkParticipant.getInttraCompanyId(),
                    e.getMessage());
            containerEventMigrationDetail.setDetailMigrationStatusDescription(message);
            containerEventMigrationDetail.setDetailSuccessFulMigrationStatus(false);
            log.error("Failed to rollback: {}", message, e);
        }
        return containerEventMigrationDetail;
    }

}
