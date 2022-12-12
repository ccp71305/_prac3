package com.inttra.mercury.booking.dgs.service;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.List;

public class DGSServiceCacheImpl implements DGSService {

    private final ServiceCache<String, DGSDetails> dgsCache;
    private final ServiceCache<String, List<DGSDetails>> dgsSearchCache;

    @Inject
    public DGSServiceCacheImpl(@Named(LocalCacheModule.DGS_DETAILS_CACHE) ServiceCache<String, DGSDetails> dgsCache,
                               @Named(LocalCacheModule.DGS_SEARCH_CACHE) ServiceCache<String, List<DGSDetails>> dgsSearchCache) {
        this.dgsCache = dgsCache;
        this.dgsSearchCache = dgsSearchCache;
    }

    @Override
    public DGSDetails getDGSDetailsByUndgNumberAndVariant(String undgNumber, String variant) {
        if (undgNumber == null) {
            return null;
        } else {
            String cacheKey = StringUtils.stripToEmpty(undgNumber) + "-" + StringUtils.stripToEmpty(variant);
            return dgsCache.getValue(cacheKey).orElse(null);
        }
    }

    @Override
    public List<DGSDetails> searchDGS(String undgNumber){
        if(undgNumber == null) {
            return Collections.emptyList();
        } else {
            return dgsSearchCache.getValue(undgNumber).orElse(Collections.emptyList());
        }
    }
}
