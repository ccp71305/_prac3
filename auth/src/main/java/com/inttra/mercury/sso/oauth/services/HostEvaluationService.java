package com.inttra.mercury.sso.oauth.services;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.cache.ServiceCache;
import com.inttra.mercury.sso.common.model.IdReferrer;
import lombok.extern.slf4j.Slf4j;


import java.util.Objects;
import java.util.Set;

import static com.inttra.mercury.sso.cache.SSOCacheModule.OAUTH_REFERRER_HOST_CACHE;
import static com.inttra.mercury.sso.common.model.Constants.OAUTH_REFERRER_HOST_CACHE_KEY;


@Slf4j
public class HostEvaluationService {
    private ServiceCache<String, Set<IdReferrer>> idReferrerHostCache;

    @Inject
    public HostEvaluationService(@Named(OAUTH_REFERRER_HOST_CACHE) ServiceCache<String, Set<IdReferrer>> idReferrerHostCache) {
        this.idReferrerHostCache = idReferrerHostCache;
    }

    public boolean isOAuthHost(String hostName) {
        Set<IdReferrer> idReferrerSet = idReferrerHostCache.getValue(OAUTH_REFERRER_HOST_CACHE_KEY).get();
        if(idReferrerSet != null && !idReferrerSet.isEmpty()) {
            return idReferrerSet.stream().anyMatch(entityReferrer -> entityReferrer.hostMatched(hostName));
        }
        return false;
    }

    public String getIdForHost(String hostname) {
        Set<IdReferrer> idReferrerSet = idReferrerHostCache.getValue(OAUTH_REFERRER_HOST_CACHE_KEY).get();
        if(idReferrerSet != null && !idReferrerSet.isEmpty()) {
            return idReferrerSet.stream().filter(Objects::nonNull)
                    .filter(idReferrer -> idReferrer.hostMatched(hostname))
                    .map(IdReferrer::getId)
                    .findFirst()
                    .orElse(null);
        }
        return null;
    }
}
