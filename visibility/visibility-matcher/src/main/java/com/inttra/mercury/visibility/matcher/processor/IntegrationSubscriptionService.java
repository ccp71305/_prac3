package com.inttra.mercury.visibility.matcher.processor;

import com.google.inject.Inject;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.subscription.model.Subscription;
import com.inttra.mercury.visibility.common.model.containerEvent.GISOutboundDetails;
import com.inttra.mercury.visibility.common.model.containerEvent.converters.StatusEventFormat;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.IntegrationProfileService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofile.model.IntegrationProfile;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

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
    private final NetworkParticipantService networkParticipantService;
    private final IntegrationProfileFormatService integrationProfileFormatService;
    private final SubscriptionService subscriptionService;
    private final IntegrationProfileService integrationProfileService;
    private final FormatService formatService;

    @Inject
    public IntegrationSubscriptionService(NetworkParticipantService networkParticipantService,
                                          IntegrationProfileFormatService integrationProfileFormatService,
                                          SubscriptionService subscriptionService,
                                          IntegrationProfileService integrationProfileService,
                                          FormatService formatService) {
        this.networkParticipantService = networkParticipantService;
        this.integrationProfileFormatService = integrationProfileFormatService;
        this.subscriptionService = subscriptionService;
        this.integrationProfileService = integrationProfileService;
        this.formatService = formatService;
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

    /* Get Status Event Subscriptions for any level of a Company
    * Start with company on a transaction, then move up the company hierarchy (by Global Company Id)
    */
    @WithLocalCache(cacheName = "CE_SUBSCRIPTION_BY_COMPANY_OR_GLOBAL_ID_CACHE", maximumSize = 500, expireAfterWriteInMinutes = 5, enableMetrics = true)
    private List<Subscription> getSubscriptionsByCompany(String inttraCompanyId) {
        return getSubscriptionsByInttraCompanyId(inttraCompanyId);
    }

    // Recursive call to SubscriptionService for each company's hierarchy
    private List<Subscription> getSubscriptionsByInttraCompanyId(String inttraCompanyId) {
        List<Subscription> subscriptions = subscriptionService.getSubscriptions(inttraCompanyId);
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

    private NetworkParticipant getParticipant(String searchId, Function<String, Optional<NetworkParticipant>>request) {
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
     * @return Map of IntegrationProfileFormatId (String) and Subscription
     */
    public Map<String, Subscription> getSubscriptionsPerIntegrationProfile(Set<Subscription> subscriptions) {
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
                .collect(Collectors.toMap(Map.Entry::getKey, (entry) -> entry.getValue().iterator().next()));
    }

    /**
     * Get details needed for GIS Outbound.
     * NOTE: Inbound Format set to be the same as the Output format. May need to change if GIS fails
     * @param integrationProfileFormatId IPF id
     * @return GIS Outbound Details
     */
    public GISOutboundDetails getGisOutboundDetails(String integrationProfileFormatId) {
        try {
            IntegrationProfileFormat ipf = integrationProfileFormatService.getIntegrationProfileFormat(integrationProfileFormatId);
            if (ipf == null || ipf.getIntegrationProfileId() == null) {
                log.warn("Could not find integration profile format for ID {}", integrationProfileFormatId);
                return null;
            }
            IntegrationProfile ip = integrationProfileService.getIntegrationProfile(String.valueOf(ipf.getIntegrationProfileId()));
            if (ip == null) {
                log.warn("Could not find integration profile for ID {}", ipf.getIntegrationProfileId());
                return null;
            }
            Format format = formatService.getFormat(String.valueOf(ipf.getFormatId()));
            if (format == null) {
                log.warn("Could not find format {}", ipf.getFormatId());
                return null;
            }

            //NOTE: Inbound format set the same as outbound format which may not work for GIS
            //If output file is not correct, then retrieve inbound format from file
            return GISOutboundDetails.builder()
                    .integrationProfileId(String.valueOf(ip.getIntegrationProfileId()))
                    .receiverEDIId(ip.getEDIId())
                    .outboundFormat(StatusEventFormat.getByFormat(format.getFormat()))
                    .inboundFormat(StatusEventFormat.getByFormat(format.getFormat()))
                    .build();
        } catch (Exception e) {
            log.warn("Failed to create GIS Details from Integration Profile Format Id: {}", integrationProfileFormatId);
            return null;
        }
    }

}
