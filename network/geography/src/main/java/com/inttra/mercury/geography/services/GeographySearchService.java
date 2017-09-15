package com.inttra.mercury.geography.services;

import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.search.SearchIndex;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Response;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

@Slf4j
@Singleton
public class GeographySearchService {
    public static final String SEAPORT_FUNCTION = "seaport";
    public static final int MAX_RESULTS = 20;
    public static final int TOP_RESULT = 1;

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
            List<Geography> seaports = geographyDao.getByFunction(SEAPORT_FUNCTION);
            seaportsIndex = new SearchIndex<>(seaports);
            log.info("Done indexing seaports");

            log.info("Start Load All Identifiers (Dated) and AKA");
            List<GeographyIdentifier<LocationIdentifierType>> allGeoDatedIdentifiers = geographyDao.getAllDatedIdentifiers();
            List<Aka> allAKA = geographyDao.getAllAKA();
            log.info("Done Load All Identifiers (Dated) and AKA");

            log.info("Start Matching and Loading Dated Identifiers & AKA");

            allGeoDatedIdentifiers.forEach(geoIdObj -> {
                searchAndAddIdentifier(geoIdObj, allGeoIndex);
                searchAndAddIdentifier(geoIdObj, seaportsIndex);
            });

            allAKA.forEach(geoAKAObj -> {
                searchAndAddAka(geoAKAObj, allGeoIndex);
                searchAndAddAka(geoAKAObj, seaportsIndex);
            });

            log.info("End Matching and Loading Dated Identifiers & AKA");
            log.info("Done search index preparation in " + (System.currentTimeMillis() - start) + " ms");
        } catch (Exception e) {
            log.error("Geo Load Failed -> Exception: ", e);
        }
    }

    private void searchAndAddAka(Aka geoAKAObj, SearchIndex<Geography> searchIndex) {
        List<Geography> geoList = searchIndex.search("|" + geoAKAObj.getParentId(), TOP_RESULT);
        if (geoList.size() > 0) {
            Geography geo = geoList.get(0);
            if (geo.getAka() != null) {
                geo.getAka().add(geoAKAObj);
            } else {
                geo.setAka(Arrays.asList(geoAKAObj));
            }
        }
    }

    private void searchAndAddIdentifier(GeographyIdentifier<LocationIdentifierType> geoIdObj, SearchIndex<Geography> searchIndex) {
        List<Geography> geoList = searchIndex.search("|" + geoIdObj.getParentId(), TOP_RESULT);
        if (geoList.size() > 0) {
            Geography geo = geoList.get(0);
            if (geo.getIdentifiers() != null) {
                geo.getIdentifiers().add(geoIdObj);
            } else {
                geo.setIdentifiers(Arrays.asList(geoIdObj));
            }
        }
    }
}
