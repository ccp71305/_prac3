package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.search.SearchIndex;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Singleton
public class GeographySearchService {
    public static final String SEAPORT_FUNCTION = "seaport";
    public static final int MAX_RESULTS = 20;

    private final GeographyDao geographyDao;
    private SearchIndex<Geography> allGeoIndex;
    private SearchIndex<Geography> seaportsIndex;

    protected AtomicBoolean cacheLoaded = new AtomicBoolean(false);

    @Inject
    public GeographySearchService(GeographyDao geographyDao) {
        this.geographyDao = geographyDao;
        initIndexes();
    }

    public List<Geography> search(String input, boolean seaportsOnly) {
        if (cacheLoaded.get()) {
            // pipe added to search from the beginning of the word, Geography specific
            final String searchBy = "|" + input.toUpperCase();
            if (seaportsOnly) {
                return seaportsIndex.search(searchBy, MAX_RESULTS);
            } else {
                return allGeoIndex.search(searchBy, MAX_RESULTS);
            }
        } else {
            throw new WebApplicationException(Response.Status.SERVICE_UNAVAILABLE);
        }
    }

    private void initIndexes() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                long start = System.currentTimeMillis();
                log.info("Start indexing all geography");
                List<Geography> allGeographies = geographyDao.getAll();
                allGeoIndex = new SearchIndex<>(allGeographies);
                log.info("Done indexing all geography");

                log.info("Start indexing seaports");
                List<Geography> seaports = geographyDao.getByFunction(SEAPORT_FUNCTION);
                seaportsIndex = new SearchIndex<>(seaports);
                log.info("Done indexing seaports");

                cacheLoaded.compareAndSet(false, true);
                log.info("Done search index preparation in " + (System.currentTimeMillis() - start) + " ms");
            } catch (Exception e) {
                log.error("Geo Load Failed -> Exception: ", e);
            }
        });
    }
}
