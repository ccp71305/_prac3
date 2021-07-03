package com.inttra.mercury.visibility.common.processor.matcher;

import com.google.inject.Inject;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.visibility.common.networkservices.format.FormatService;
import com.inttra.mercury.visibility.common.networkservices.format.model.Format;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.IntegrationProfileFormatService;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormat;
import com.inttra.mercury.visibility.common.networkservices.integrationprofileformat.model.IntegrationProfileFormatAttribute;
import com.inttra.mercury.visibility.common.networkservices.participant.NetworkParticipantService;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.visibility.common.networkservices.subscription.SubscriptionService;
import com.inttra.mercury.visibility.common.networkservices.subscription.model.Subscription;
import lombok.extern.slf4j.Slf4j;
import org.apache.logging.log4j.util.Strings;

import java.util.ArrayList;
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
                    Format format = formatService.getFormat(String.valueOf(integrationProfileFormat.getFormatId()));
                    if (!OUTBOUND_FORMAT_DIRECTION.equalsIgnoreCase(format.getDirectionCode())) {
                        return null;
                    }
                    //Default values to 1 when not present, instead of failing
                    if (integrationProfileFormat.getIntegrationProfileFormatAttributes() == null) {
                        integrationProfileFormat.setIntegrationProfileFormatAttributes(new ArrayList<>());
                    }
                    if (integrationProfileFormat.getTransactionsPerFile() == null) {
                        log.warn("IPF ID: {}, missing Transactions Per File. Defaulting to 1", integrationProfileFormat.getIntegrationProfileFormatId());
                        integrationProfileFormat.getIntegrationProfileFormatAttributes().add(createTransactionsPerFileAttribute());
                    }
                    if (integrationProfileFormat.getTimeLimitInMinutes() == null) {
                        log.warn("IPF ID: {}, missing Time Limit In Minutes. Defaulting to 1", integrationProfileFormat.getIntegrationProfileFormatId());
                        integrationProfileFormat.getIntegrationProfileFormatAttributes().add(createRimeLimitInMinutesAttribute());
                    }
                    return Map.entry(integrationProfileFormat, entry.getValue().iterator().next());
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private IntegrationProfileFormatAttribute createTransactionsPerFileAttribute() {
        return createIntegrationProfileFormatAttribute(IntegrationProfileFormatAttribute.ATTRIBUTES.transactionsPerFile.name(), "1");
    }

    private IntegrationProfileFormatAttribute createRimeLimitInMinutesAttribute() {
        return createIntegrationProfileFormatAttribute(IntegrationProfileFormatAttribute.ATTRIBUTES.timeLimitInMinutes.name(), "1");
    }

    private IntegrationProfileFormatAttribute createIntegrationProfileFormatAttribute(String code, String value) {
        return new IntegrationProfileFormatAttribute(-1, code, value, null, null, null, null);
    }
}
