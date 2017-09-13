package com.inttra.mercury.geography.services;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.search.SearchIndex;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Slf4j
@Singleton
public class GeographySearchService {
    public static final String WATER_PORT_FUNCTION = "waterport";
    public static final int MAX_RESULTS = 20;

    private final GeographyDao geographyDao;
    private SearchIndex<Geography> allGeoIndex;
    private SearchIndex<Geography> waterPortsIndex;

    @Inject
    public GeographySearchService(GeographyDao geographyDao) {
        this.geographyDao = geographyDao;
        initIndexes();
    }

    public List<Geography> search(String input, String function) {
        // pipe added to search from the beginning of the word, Geography specific
        final String searchBy = "|" + input.toUpperCase();
        if (StringUtils.isBlank(function)) {
            return allGeoIndex.search(searchBy, MAX_RESULTS);
        } else if (WATER_PORT_FUNCTION.equals(function)) {
            return waterPortsIndex.search(searchBy, MAX_RESULTS);
        }
        return ImmutableList.of();
    }

    private void initIndexes() {
        try {
            long start = System.currentTimeMillis();
            log.info("Start indexing all geography");
            List<Geography> allGeographies = geographyDao.getAll();
            allGeoIndex = new SearchIndex<>(allGeographies);
            log.info("Done indexing all geography");

            log.info("Start indexing water ports");
            List<Geography> waterPorts = geographyDao.getByFunction(WATER_PORT_FUNCTION);
            waterPortsIndex = new SearchIndex<>(waterPorts);
            log.info("Done indexing water ports");

            log.info("Done search index preparation in " + (System.currentTimeMillis() - start) + " ms");
        } catch (Exception e) {
            log.error("Exception: ", e);
        }
    }
}
