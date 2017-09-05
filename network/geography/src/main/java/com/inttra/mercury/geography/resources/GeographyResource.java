package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.GeographyDao;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/reference/geography")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class GeographyResource {

    public static final String DATE_FORMAT = "yyyy-MM-dd";

    private final GeographyDao persistenceLayer;

    private static final String GEO_CACHE = "GEO_CACHE";

    private final ConcurrentHashMap<String, Object> cache = new ConcurrentHashMap<>();
    private AtomicBoolean cacheLoaded = new AtomicBoolean(false);

    @Inject
    public GeographyResource(GeographyDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
        loadGeoTypeAheadCache();
    }

    @GET
    @Path("/all")
    @Timed
    public List<Geography> getAll() {
        try {
            return persistenceLayer.getAll();
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @GET
    @Path("/{code}")
    @Timed
    public Geography getByLocationCode(@PathParam("code") String code,
                                       @QueryParam("effectiveDate") String dateString) {
        try {
            if (Strings.isNullOrEmpty(code)) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            LocalDate localDate = null;

            if (!Strings.isNullOrEmpty(dateString)) {
                Date date = new SimpleDateFormat(DATE_FORMAT).parse(dateString);
                localDate = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
            }
            Geography geography = persistenceLayer.getByLocationCode(code, localDate);
            if (geography != null) {
                updateUnLocode(geography);
            }
            return geography;
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        } catch (ParseException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Path("/codes")
    @Timed
    public List<Geography> getByLocationCodes(@QueryParam("code") final List<String> codes) {
        try {
            if (codes.isEmpty()) {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
            final List<Geography> geographies = persistenceLayer.getByLocationCodes(codes);
            if (geographies != null) {
                updateUnLocode(geographies);
            }
            return geographies;
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.NOT_FOUND);
        }
    }

    @GET
    @Path("/search")
    @Timed
    public List<Geography> search(@QueryParam("input") String input) {
        final String textinput = "|" + input.toUpperCase();
        String[] geokeys;
        if (!Strings.isNullOrEmpty(input)) {
            if (cacheLoaded.get()) {
                geokeys = (String[]) cache.get(GEO_CACHE);
            } else {
                throw new WebApplicationException(Response.Status.SERVICE_UNAVAILABLE);
            }

            int c = 0;
            List<Geography> searchList = new ArrayList<>();
            PriorityQueue<String> sortedResults = new PriorityQueue<>((o1, o2) -> {
                int i1 = o1.indexOf(textinput);
                int i2 = o2.indexOf(textinput);

                if (i1 == i2) {
                    return o1.compareTo(o2);
                } else if (i1 < i2) {
                    return -1;
                } else {
                    return 1;
                }
            });

            for (int i = 0; i < geokeys.length; i++) {
                if (geokeys[i].contains(textinput)) {
                    sortedResults.add(geokeys[i]);
                }
            }

            for (int i = 0; i < 20; i++) {
                if (!sortedResults.isEmpty()) {
                    searchList.add((Geography) cache.get(sortedResults.remove()));
                }
            }

            return searchList;
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    private void loadGeoTypeAheadCache() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        executor.submit(() -> {
            try {
                String[] geokeys;
                List<Geography> geographies = getAll();

                log.info("Geo Cache Map Load Start");
                long mapStartTime = System.currentTimeMillis();

                geokeys = new String[geographies.size()];
                cache.put(GEO_CACHE, geokeys);
                for (int i = 0; i < geographies.size(); i++) {
                    Geography geo = geographies.get(i);
                    geokeys[i] = geo.searchString().toUpperCase();
                    cache.put(geokeys[i], geo);
                }
                Arrays.sort(geokeys);
                cacheLoaded.compareAndSet(false, true);
                log.info("Cache Map Load Time: " + (System.currentTimeMillis() - mapStartTime));
                log.info("Geo Cache Load Complete");
            } catch (Exception e) {
                log.error("Load Failed: " + e.getMessage());
                log.error("Exception: ", e);
            }
        });
    }

    private void updateUnLocode(Geography geography) {
            final String unlocode = geography.getIdentifiers().stream()
                  .filter(x -> x.getType() == LocationIdentifierType.UNLOCODE)
                  .findAny()
                  .map(GeographyIdentifier::getValue)
                  .orElse(null);
            geography.setUnLocode(unlocode);
    }

    private void updateUnLocode(final List<Geography> geographies) {
        geographies.forEach(this::updateUnLocode);
    }
}
