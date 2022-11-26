package com.inttra.mercury.visibility.common.networkservices.participant;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cache.local.ServiceCache;
import com.inttra.mercury.cache.local.WithLocalCache;
import com.inttra.mercury.visibility.common.networkservices.participant.model.Alias;
import com.inttra.mercury.visibility.common.networkservices.participant.model.NetworkParticipant;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.WebApplicationException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Slf4j
@Singleton
public class ParticipantService {
    private static final String INTTRA_COMPANY_ID = "1000";
    private final ParticipantAliasService participantAliasService;
    private final NetworkParticipantService networkParticipantService;
    private final NetworkParticipant INTTRA;

    private final ServiceCache<Map<String, Object>, NetworkParticipant> resolveAliasByOwnerIdCache;
    private final ServiceCache<Map<String, Object>, NetworkParticipant> resolveCustomerRecipientCache;

    @Inject
    public ParticipantService(ParticipantAliasService participantAliasService,
                              NetworkParticipantService networkParticipantService) {
        this.participantAliasService = participantAliasService;
        this.networkParticipantService = networkParticipantService;
        INTTRA = getInttraCompany();
        LoadingCache<Map<String, Object>, Optional<NetworkParticipant>> loadingCache1 = CacheBuilder.newBuilder()
                .maximumSize(150000)
                .expireAfterWrite(360, TimeUnit.MINUTES)
                .build(resolveAliasByOwnerIdCacheLoader());
        resolveAliasByOwnerIdCache = new ServiceCache<Map<String, Object>, NetworkParticipant>(loadingCache1, "RESOLVE_COMPANY_ALIAS_BY_ID_CACHE");

        LoadingCache<Map<String, Object>, Optional<NetworkParticipant>> loadingCache2 = CacheBuilder.newBuilder()
                .maximumSize(150000)
                .expireAfterWrite(360, TimeUnit.MINUTES)
                .build(resolveCustomerRecipientCacheLoader());
        resolveCustomerRecipientCache = new ServiceCache<Map<String, Object>, NetworkParticipant>(loadingCache2, "RESOLVE_CUSTOMER_RECIPIENT_CACHE");
    }

    private NetworkParticipant getInttraCompany() {
        Optional<NetworkParticipant> optionalNetworkParticipant = getByInntraCompanyId(INTTRA_COMPANY_ID);
        return optionalNetworkParticipant.orElseThrow(() -> new IllegalArgumentException("Cannot find INTTRA Company"));
    }

    public Optional<NetworkParticipant> getByInntraCompanyId(String inttraCompanyId) {
        try {
            // check for integer value
            Integer.parseInt(inttraCompanyId);
            return networkParticipantService.getByInttraCompanyId(inttraCompanyId);
        } catch (NumberFormatException nfe) {
            return Optional.empty();
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> getByScacCode(String scacCode) {
        try {
            return networkParticipantService.getByScacCode(scacCode);
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> getByGlobalId(String globalId) {
        try {
            return networkParticipantService.getByGlobalId(globalId);
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> getById(int id) {
        try {
            return networkParticipantService.getById(id);
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return Optional.empty();
        }
    }

    public Optional<NetworkParticipant> resolveInttraOwnedAlias(String aliasValue) {
        return resolveAliasByOwnerId(INTTRA.getId(), aliasValue);
    }

    public Alias getAliasForParticipant(int ownerId, int participantId) {
        try {
            return participantAliasService.getByParticipantId(participantId, ownerId);
        } catch (WebApplicationException wae) {
            log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
            return null;
        }
    }

    @WithLocalCache(cacheName = "RESOLVE_COMPANY_ALIAS_BY_COMPANY_CACHE", maximumSize = 150000, expireAfterWriteInMinutes = 360, enableMetrics = true)
    public Optional<NetworkParticipant> resolveAliasByInttraCompanyId(String ownerInttraCompanyId, String aliasValue) {
        log.info("CACHE: {} - ownerInttraCompanyId: {}, aliasValue: {}", "RESOLVE_COMPANY_ALIAS_BY_COMPANY_CACHE", ownerInttraCompanyId, aliasValue);
        Optional<NetworkParticipant> owner = getByInntraCompanyId(ownerInttraCompanyId);
        return owner.flatMap(networkParticipant -> resolveAliasByOwnerId(networkParticipant.getId(), aliasValue));
    }

    private CacheLoader<Map<String, Object>, Optional<NetworkParticipant>> resolveAliasByOwnerIdCacheLoader() {
        return new CacheLoader<Map<String, Object>, Optional<NetworkParticipant>>() {
            public Optional<NetworkParticipant> load(Map<String, Object> key) throws Exception {
                log.info("CACHE: {} - ownerId: {}, aliasValue: {}", "RESOLVE_COMPANY_ALIAS_BY_ID_CACHE", key, "none");
                // Get alises by alias name
                // Removed sorting. May need to add it back if results are not as expected
                List<Alias> npAliases = new ArrayList<>();
                try {
                    npAliases.addAll(participantAliasService.getByAliasName((String)key.get("aliasValue"), (int)key.get("ownerId"))
                            .stream()
                            .filter(Alias::isActive)
                            .collect(Collectors.toList()));
                } catch (WebApplicationException wae) {
                    log.warn("Network Participant API Error: {}", wae.getMessage(), wae);
                }

                // Find first alias with default company set, then by first alias with prime set
                // If nothing is found, then get first entry in the list or null if list is null
                Optional<Alias> optionalAlias = npAliases
                        .stream()
                        .filter(Alias::isDefaultCompany)
                        .findFirst()
                        .or(() -> {
                            return Optional.ofNullable(npAliases.size() > 0 ? npAliases.get(0) : null);
                        });
                return optionalAlias.flatMap(alias -> getById(alias.getRefId()));
            }
        };
    }

    public Optional<NetworkParticipant> resolveAliasByOwnerId(int ownerId, String aliasValue) {
        log.info("Call method with param resolveAliasByOwnerId");
        Map<String, Object> params = Map.of("ownerId", ownerId, "aliasValue", aliasValue);
        return resolveAliasByOwnerIdCache.getValue(params);
    }

    private CacheLoader<Map<String, Object>, Optional<NetworkParticipant>> resolveCustomerRecipientCacheLoader() {
        return new CacheLoader<Map<String, Object>, Optional<NetworkParticipant>>() {
            public Optional<NetworkParticipant> load(Map<String, Object> key) throws Exception {
                log.info("CACHE: {} - ownerId: {}, aliasValue: {}", "RESOLVE_CUSTOMER_RECIPIENT_CACHE", key, "none");
                int ownerId = (int)key.get("ownerId");
                String aliasValue = (String)key.get("aliasValue");
                Optional<NetworkParticipant> networkParticipant =  resolveAliasByOwnerId(ownerId, aliasValue);
                if (networkParticipant.isEmpty()) {
                    networkParticipant = getByInntraCompanyId(aliasValue);
                }
                return networkParticipant;
            }
        };
    }

    public NetworkParticipant resolveCustomerRecipient(int ownerId, String aliasValue) {
        log.info("Call method with param resolveCustomerRecipient");
        Map<String, Object> params = Map.of("ownerId", ownerId, "aliasValue", aliasValue);
        return resolveCustomerRecipientCache.getValue(params).orElse(null);
    }

}
