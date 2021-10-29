package com.inttra.mercury.visibility.matcher.processor;


import com.google.inject.Inject;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.subscription.ContainerEventPreferences;
import com.inttra.mercury.visibility.common.model.containerEvent.ReferenceType;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Action;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.util.Strings;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/* Convenience class for collecting subscriptions (by company and global id) and
 * selecting one subscription per Integration profile
 */
@Slf4j
public class IntegrationSubscriptionService {
    public static final String OUTBOUND_FORMAT_DIRECTION = "outbound";
    private final NetworkParticipantService networkParticipantService;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final SubscriptionService subscriptionService;
    private final FormatService formatService;

    @Inject
    public IntegrationSubscriptionService(NetworkParticipantService networkParticipantService,
                                          IntegrationProfileFormatService integrationProfileFormatService,
                                          SubscriptionService subscriptionService,
                                          FormatService formatService) {
        this.networkParticipantService = networkParticipantService;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.subscriptionService = subscriptionService;
        this.formatService = formatService;
    }

    /**
     * Get active Track & Trace subscriptions configured with
     * an EDI ID Integration Profile Format ( i.e. setup for file transfer)
     * for the list of customers
     * @param recipients List of Network Participants
     * @return Set of Track & Trace Subscriptions associated with the list of INTTRA Company Ids
     */
    public Set<Subscription> getOutboundSubscriptionsByParticipant(Set<NetworkParticipant> recipients) {
        Set<String> companyIds = (recipients != null)
                ? recipients
                .stream()
                .map(NetworkParticipant::getInttraCompanyId)
                .collect(Collectors.toSet())
                : null;
        return this.getOutboundSubscriptionsByCompanyId(companyIds);
    }

    /**
     * Get active Track & Trace subscriptions configured with
     * an EDI ID Integration Profile Format ( i.e. setup for file transfer)
     * for the list of customers
     * @param companyIds List of INTTRA Company Ids
     * @return Set of Track & Trace Subscriptions associated with the list of INTTRA Company Ids
     */
    public Set<Subscription> getOutboundSubscriptionsByCompanyId(Set<String> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return new HashSet<>();
        }
        return companyIds.stream()
                .flatMap(companyId -> getOutboundSubscriptionsByCompany(companyId).stream())
                .collect(Collectors.toCollection(HashSet::new));
    }

    /* Get Container Event Outbound Subscriptions for any level of a Company
     * Start with company on a transaction, then move up the company hierarchy (by Global Company Id)
     * Ignore invalid configurations:
     *  - Invalid IPF ID
     *  - Format is not for Outbound Container Event
     */
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_COMPANY_OR_GLOBAL_ID_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 5, enableMetrics = true)
    private List<Subscription> getOutboundSubscriptionsByCompany(String inttraCompanyId) {
        return getSubscriptionsByInttraCompanyId(inttraCompanyId)
                .stream()
                .filter(subscription ->  subscription.getActiveFlag()
                        && !subscription.getEDIActions().isEmpty())
                .peek(subscription -> {
                    // Update outbound preferences
                    subscription.setPreferences(validateOutboundPreferences(subscription.getPreferences()));

                    // only collect valid IPF with Container Event Outbound formats
                    List<Action> actions = subscription.getEDIActions()
                            .stream()
                            .filter(action -> {
                                IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(action.getRefId());
                                if (integrationProfileFormat == null) {
                                    log.error("Invalid IPF Id {}, for Subscription Id {}", action.getRefId(), subscription.getHashKey());
                                    return false;
                                }

                                Format format = formatService.getFormat(String.valueOf(integrationProfileFormat.getFormatId()));
                                if (format == null) {
                                    log.error("Invalid Format Id {}, for IPF Id {}", integrationProfileFormat.getFormatId(), action.getRefId());
                                    return false;
                                } else {
                                    return OUTBOUND_FORMAT_DIRECTION.equalsIgnoreCase(format.getDirectionCode());
                                }
                            })
                            .collect(Collectors.toList());
                    subscription.setActions(actions);
                })
                .filter(subscription -> !subscription.getEDIActions().isEmpty())
                .collect(Collectors.toList());
    }

    private Map<String, String> validateOutboundPreferences(Map<String, String> preferences) {
        preferences = Objects.requireNonNullElse(preferences, new HashMap<>());
        resolveBooleanValue(preferences, ContainerEventPreferences.includeSealNumbers.name(), false);
        resolveBooleanValue(preferences, ContainerEventPreferences.isoContainerCodeToGroupCode.name(), false);
        resolveBooleanValue(preferences, ContainerEventPreferences.sendOnlyInttraBooking.name(), false);
        resolveCarrierList(preferences, ContainerEventPreferences.excludedCarrierList.name());
        resolveReferenceList(preferences, ContainerEventPreferences.includeTransactionReferences.name());
        return preferences;
    }

    private void resolveBooleanValue(Map<String, String> preferences, String key, Boolean defaultResult) {
        String value = preferences.get(key);
        if (com.google.common.base.Strings.isNullOrEmpty(value)) {
            preferences.put(key, defaultResult.toString());
        } else {
            try {
                Boolean.parseBoolean(value);
            } catch (Exception e) {
                preferences.put(key, defaultResult.toString());
            }
        }
    }

    private void resolveCarrierList(Map<String, String> preferences, String key) {
        String value = preferences.get(key);
        if (com.google.common.base.Strings.isNullOrEmpty(value)) {
            preferences.put(key, "");
        } else {
            preferences.put(key, value.toUpperCase().replaceAll(" ", "") + ",");
        }
    }

    private void resolveReferenceList(Map<String, String> preferences, String key) {
        String value = preferences.get(key);
        if (com.google.common.base.Strings.isNullOrEmpty(value)) {
            preferences.put(key, null);
        } else {
            String validatedReferences =
                    Arrays.stream(value.replaceAll(" ", "").split(","))
                            .filter(StringUtils::isNotBlank)
                            .map(referenceName -> {
                                try {
                                    return ReferenceType.valueOf(referenceName);
                                } catch (Exception e) {
                                    return null;
                                }
                            })
                            .filter(Objects::nonNull)
                            .map(ReferenceType::name)
                            .collect(Collectors.joining(","));
            preferences.put(key, validatedReferences);
        }
    }

    // Recursive call to SubscriptionService for each company's hierarchy
    private List<Subscription> getSubscriptionsByInttraCompanyId(String inttraCompanyId) {
        List<Subscription> subscriptions = subscriptionService.getSubscriptionsByCompanyId(inttraCompanyId);
        if (subscriptions.isEmpty()) {
            NetworkParticipant participant = getParticipant(inttraCompanyId, networkParticipantService::getByInttraCompanyId);
            if (participant != null && Strings.isNotBlank(participant.getGlobalId())) {
                NetworkParticipant globalParent = getParticipant(inttraCompanyId, networkParticipantService::getByGlobalId);
                if (globalParent != null) {
                    subscriptions = getSubscriptionsByInttraCompanyId(globalParent.getInttraCompanyId());
                }
            }
        }
        return subscriptions;
    }

    private NetworkParticipant getParticipant(String searchId, Function<String, Optional<NetworkParticipant>> request) {
        try {
            Optional<NetworkParticipant> networkParticipant = request.apply(searchId);
            return networkParticipant.orElse(null);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * For a given set of subscriptions, select one subscription per IntegrationProfileFormatId
     * In other words, for each unique integration profile format id, there will only be one subscription.
     * @param subscriptions - Set of subscriptions which may reference an integration profile more than once
     * @return Map of IntegrationProfileFormat (IPF Object) and Subscription
     */
    public Map<IntegrationProfileFormat, Subscription> getSubscriptionsPerIntegrationProfileFormat(Set<Subscription> subscriptions) {
        if (subscriptions == null || subscriptions.isEmpty()) {
            return Collections.emptyMap();
        }
        Map<String, Set<Subscription>> subscriptionsPerIpf = new HashMap<>();
        subscriptions.forEach(subscription -> {
            subscription.getEDIActions().forEach(ediAction -> {
                Set<Subscription> ipfSubscriptions = subscriptionsPerIpf.getOrDefault(ediAction.getRefId(), new HashSet<>());
                ipfSubscriptions.add(subscription);
                subscriptionsPerIpf.put(ediAction.getRefId(), ipfSubscriptions);
            });
        });
        return subscriptionsPerIpf
                .entrySet()
                .stream()
                .map(entry -> {
                    IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(entry.getKey());
                    return Map.entry(integrationProfileFormat, entry.getValue().iterator().next());
                })
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }
}

