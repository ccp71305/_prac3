package com.inttra.mercury.booking.dgs.service;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import com.inttra.mercury.booking.config.LocalCacheModule;
import com.inttra.mercury.booking.model.DGSDetails;
import com.inttra.mercury.booking.networkservices.ServiceCache;
import org.apache.commons.lang3.StringUtils;

public class DGSServiceCacheImpl implements DGSService {

    private final ServiceCache<String, DGSDetails> dgsCache;

    @Inject
    public DGSServiceCacheImpl(@Named(LocalCacheModule.DGS_CACHE) ServiceCache<String, DGSDetails> dgsCache) {
        this.dgsCache = dgsCache;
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
}
