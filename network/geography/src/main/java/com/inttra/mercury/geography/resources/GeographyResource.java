package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.services.GeographySearchService;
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
import java.util.Date;
import java.util.List;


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
    private final GeographySearchService geographySearchService;

    @Inject
    public GeographyResource(GeographyDao persistenceLayer, GeographySearchService geographySearchService) {
        this.persistenceLayer = persistenceLayer;
        this.geographySearchService = geographySearchService;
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
    public List<Geography> getByLocationCode(@PathParam("code") String code,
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
            List<Geography> geography = persistenceLayer.getByLocationCode(code, localDate);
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
    public List<Geography> search(@QueryParam("input") String input, @QueryParam("seaports") boolean seaportsOnly) {
        if (!Strings.isNullOrEmpty(input)) {
            return geographySearchService.search(input, seaportsOnly);
        } else {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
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
