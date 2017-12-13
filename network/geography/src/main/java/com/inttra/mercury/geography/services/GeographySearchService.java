package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.search.SearchIndex;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.List;

@Slf4j
@Singleton
public class GeographySearchService {
    public static final String SEAPORT_FUNCTION = "seaport";
    public static final int MAX_RESULTS = 20;

    private final GeographyDao geographyDao;
    private SearchIndex<Geography> allGeoIndex;
    private SearchIndex<Geography> seaportsIndex;

    @Inject
    public GeographySearchService(GeographyDao geographyDao) {
        this.geographyDao = geographyDao;
        initIndexes();
    }

    public List<Geography> search(String input, boolean seaportsOnly) {
        // pipe added to search from the beginning of the word, Geography specific
        final String searchBy = "|" + input.toUpperCase();
        if (seaportsOnly) {
            return seaportsIndex.search(searchBy, MAX_RESULTS);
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

            log.info("Start indexing seaports");
            List<Geography> seaports = geographyDao.getAllByFunction(SEAPORT_FUNCTION);
            seaportsIndex = new SearchIndex<>(seaports);
            log.info("Done indexing seaports");

            log.info("Done search index preparation in " + (System.currentTimeMillis() - start) + " ms");
        } catch (Exception e) {
            log.error("Geo Load Failed -> Exception: ", e);
            throw new RuntimeException("Failed to start the application", e);
        }
    }
}
