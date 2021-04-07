package com.inttra.mercury.sso.saml.services.metadata;

import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.saml.model.EntityReferrer;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Named;
import java.util.Objects;
import java.util.Set;

import static com.inttra.mercury.auth.config.LocalCacheModule.REFERRER_HOSTS_CACHE;
import static com.inttra.mercury.sso.saml.services.common.Constants.REFERRER_HOST_CACHE_KEY;

@Slf4j
public class HostEvaluationService {



    private ServiceCache<String, Set<EntityReferrer>> entityReferrerHostCache;

    @Inject
    public HostEvaluationService(@Named(REFERRER_HOSTS_CACHE) ServiceCache<String, Set<EntityReferrer>> entityReferrerHostCache) {
        this.entityReferrerHostCache = entityReferrerHostCache;
    }

    public boolean isSAMLHost(String hostname) {
        Set<EntityReferrer>  entityReferrerSet = entityReferrerHostCache.getValue(REFERRER_HOST_CACHE_KEY).get();
        if(entityReferrerSet != null && !entityReferrerSet.isEmpty()) {
            return entityReferrerSet.stream().anyMatch(entityReferrer -> entityReferrer.hostMatched(hostname));
        }
        return false;
    }

    public String getEntityIdForHost(String hostname) {
        Set<EntityReferrer>  entityReferrerSet = entityReferrerHostCache.getValue(REFERRER_HOST_CACHE_KEY).get();
        if(entityReferrerSet != null && !entityReferrerSet.isEmpty()) {
            return entityReferrerSet.stream().filter(Objects::nonNull)
                    .filter(entityReferrer -> entityReferrer.hostMatched(hostname))
                    .map(EntityReferrer::getEntityId)
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }




}
