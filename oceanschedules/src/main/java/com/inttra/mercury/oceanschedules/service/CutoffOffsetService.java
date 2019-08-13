package com.inttra.mercury.oceanschedules.service;

import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.client.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.model.ScheduleCutoffOffset;
import com.inttra.mercury.oceanschedules.persistence.cutoffOffset.ScheduleCutoffOffsetDao;
import com.inttra.mercury.oceanschedules.model.CutoffOffset;
import lombok.extern.slf4j.Slf4j;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Added ServiceCache to avoid always hitting database for lookup
 * The results for a given key are always saved to the cache, even if the result is null (i.e. not found in database)
 * This avoids acalling the database for any known key value.
 */
@Singleton
@Slf4j
public class CutoffOffsetService {
    private final static String SEPARATOR = "~~~";
    private final ScheduleCutoffOffsetDao cutoffOffsetDao;
    private final ServiceCache<String, Optional<CutoffOffset>> terminalCutoffCache;

    @Inject
    public CutoffOffsetService(ScheduleCutoffOffsetDao cutoffOffsetDao) {
        this.cutoffOffsetDao = cutoffOffsetDao;
        this.terminalCutoffCache = new ServiceCache<>(createCacheLoaderForTerminalCutoff());
    }

    public Optional<List<CutoffOffset>> getAll() {
        return convertToCutoffOffsetList(cutoffOffsetDao.getAll());
    }

    public Optional<List<CutoffOffset>> getByScac(String scac) {
        return convertToCutoffOffsetList(cutoffOffsetDao.getByScac(scac));
    }

    public Optional<CutoffOffset> getByScacAndLocation(String scac, String unloc) {
        String scacUnLocKey = scac + SEPARATOR + unloc;
        return terminalCutoffCache.getValue(scacUnLocKey);
    }

    private Optional<List<CutoffOffset>> convertToCutoffOffsetList(List<ScheduleCutoffOffset> scheduleCutoffOffsetList) {
        if (scheduleCutoffOffsetList == null || scheduleCutoffOffsetList.isEmpty()) {
            return Optional.empty();
        }
        List<CutoffOffset> list = new ArrayList<CutoffOffset>();
        for (ScheduleCutoffOffset cutoff : scheduleCutoffOffsetList) {
            list.add(mapToCutoffOffset(cutoff));
        }
        return Optional.of(list);
    }

    /**
     */
    private CacheLoader<String, Optional<CutoffOffset>> createCacheLoaderForTerminalCutoff() {
        return new CacheLoader<String,Optional<CutoffOffset>>() {
            @Override
            public Optional<CutoffOffset> load(final String scacUnLocKey) throws Exception {
                String[] values = scacUnLocKey.split(SEPARATOR);
                return Optional.ofNullable(mapToCutoffOffset(cutoffOffsetDao.getByScacAndLocation(values[0], values[1])));
            }
        };
    }

    private CutoffOffset mapToCutoffOffset(ScheduleCutoffOffset scheduleCutoffOffset) {
        if (scheduleCutoffOffset == null) {
            return null;
        }
        CutoffOffset cutoffOffset = new CutoffOffset();
        cutoffOffset.setScac(scheduleCutoffOffset.getScac());
        cutoffOffset.setUnloc(scheduleCutoffOffset.getUnloc());
        cutoffOffset.setTerminalCutoffOffset(scheduleCutoffOffset.getTerminalCutoff());
        return cutoffOffset;
    }
}
