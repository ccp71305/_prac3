package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.search.SearchIndex;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Singleton
public class GeographySearchService {
    public static final String WATER_PORT_FUNCTION = "waterport";
    public static final int MAX_RESULTS = 20;

    private final GeographyDao geographyDao;
    private final AtomicBoolean isInitialized = new AtomicBoolean();

    private SearchIndex<Geography> allGeoIndex;
    private SearchIndex<Geography> waterPortsIndex;

    @Inject
    public GeographySearchService(GeographyDao geographyDao) {
        this.geographyDao = geographyDao;
        initIndexes();
    }

    public List<Geography> search(String input, String function) {
        if (!isInitialized.get()) {
            throw new RuntimeException("Geo Search Service is not yet ready for use");
        }
        final String searchBy = "|" + input.toUpperCase();
        if (WATER_PORT_FUNCTION.equals(function)) {
            return waterPortsIndex.search(searchBy, MAX_RESULTS);
        } else {
            return allGeoIndex.search(searchBy, MAX_RESULTS);
        }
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
            isInitialized.compareAndSet(false, true);
        } catch (Exception e) {
            log.error("Exception: ", e);
        }
    }
}
