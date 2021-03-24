package com.inttra.mercury.visibility.processor.match;

import com.google.inject.Inject;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.processor.match.model.IntegrationSubscription;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

import java.util.Collections;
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
    private final NetworkParticipantService networkParticipantService;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final SubscriptionService subscriptionService;

    @Inject
    public IntegrationSubscriptionService(NetworkParticipantService networkParticipantService,
                                          IntegrationProfileFormatService integrationProfileFormatService,
                                          SubscriptionService subscriptionService) {
        this.networkParticipantService = networkParticipantService;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.subscriptionService = subscriptionService;
    }

    /**
     * Get active Track & Trace subscriptions configured with
     * an EDI ID Integration Profile Format ( i.e. setup for file transfer)
     * for the list of customers
     * @param companyIds List of INTTRA Company Ids
     * @return Set of Track & Trace Subscriptions associated with the list of INTTRA Company Ids
     */
    public Set<Subscription> getSubscriptions(Set<String> companyIds) {
        if (companyIds == null || companyIds.isEmpty()) {
            return Collections.emptySet();
        }
        return companyIds.stream()
                .flatMap(companyId -> getSubscriptionsByCompany(companyId).stream())
                .filter(Objects::nonNull)
                .filter(subscription -> subscription.getActiveFlag()
                        && !subscription.getEDIActions().isEmpty())
                .collect(Collectors.toSet());
    }

    /* Get Subscription by Company Id, then by Global Company Id */
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_COMPANY_OR_GLOBAL_ID_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 5, enableMetrics = true)
    private List<Subscription> getSubscriptionsByCompany(String inttraCompanyId) {
        List<Subscription> subscriptions = subscriptionService.getSubscriptions(inttraCompanyId);
        if (subscriptions.isEmpty()) {
            NetworkParticipant participant = getParticipant(inttraCompanyId, networkParticipantService::getByInttraCompanyId);
            if (participant != null && Strings.isNotBlank(participant.getGlobalId())) {
                NetworkParticipant globalParent = getParticipant(inttraCompanyId, networkParticipantService::getByGlobalId);
                if (globalParent != null) {
                    subscriptions = subscriptionService.getSubscriptions(globalParent.getInttraCompanyId());
                }
            }
        }
        return subscriptions;
    }

    private NetworkParticipant getParticipant(String searchId, Function<String, Optional<NetworkParticipant>>request) {
        try {
            Optional<NetworkParticipant> networkParticipant = request.apply(searchId);
            return networkParticipant.orElse(null);
        } catch (Exception e) {
            return null;
        }
    }
    /**
     * For a given set of subscriptions (which may reference the same integration profile - i.e. have duplicates)
     * select (randomly) one subscription per integration profile
     * @param subscriptions - Set of subscriptions which may reference an integration profile more than once
     * @return Map of IntegrationSubscription - single randomly selected subscription per integration profile
     */
    public Map<String, IntegrationSubscription> getSubscriptionsPerIntegrationProfile(Set<Subscription> subscriptions) {
        if (subscriptions == null || subscriptions.isEmpty()) {
            return Collections.emptyMap();
        }
        return subscriptions.stream()
                .flatMap(subscription -> {
                    return subscription.getEDIActions()
                            .stream()
                            .map(action -> {
                                IntegrationProfileFormat integrationProfileFormat = integrationProfileFormatService.getIntegrationProfileFormat(action.getRefId());
                                return (integrationProfileFormat != null)
                                        ? new IntegrationSubscription(String.valueOf(integrationProfileFormat.getIntegrationProfileId()), action.getRefId(), subscription)
                                        : null;
                            })
                            .filter(Objects::nonNull);
                })
                .collect(Collectors.toMap(IntegrationSubscription::getIntegrationProfileId,
                        integrationProfileSubscription -> integrationProfileSubscription,
                        (integrationProfileSubscription1, integrationProfileSubscription2) -> integrationProfileSubscription1));
    }

}
