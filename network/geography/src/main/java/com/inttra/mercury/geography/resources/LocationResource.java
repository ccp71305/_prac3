package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Country;
import com.inttra.mercury.geography.model.GeographyIdentifier;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import io.dropwizard.validation.Validated;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/reference/location")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LocationResource {

    private final LocationDao persistenceLayer;

    @Inject
    public LocationResource(LocationDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }


    /**
     * {@inheritDoc}
     */
    @POST
    @RolesAllowed({"NETWORK_ADMIN"})
    @Timed
    public Location addNewLocation(@Validated Location location) {
        try {
            return persistenceLayer.addNewLocation(location);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    @Timed
    public Location updateLocation(@Validated Location location, @PathParam("id") int id) {
        try {
            if (id == location.getId()) {
                return persistenceLayer.upsertLocation(location);
            } else {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }


    @DELETE
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    @Timed
    public void delete(@PathParam("id") int id) {
        persistenceLayer.deleteLocation(id);
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Path("/{id}")
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public Location getLocationById(@PathParam("id") int id) {
        try {
            return persistenceLayer.getLocationById(id);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @RolesAllowed({"NETWORK_USER", "NETWORK_ADMIN"})
    @Timed
    public List<Location> getLocation(@QueryParam("standardName") String standardName,
                                      @QueryParam("countryReference") int countryReference,
                                      @QueryParam("subdivisionReference") int subdivisionReference,
                                      @QueryParam("latitude") String latitude,
                                      @QueryParam("longitude") String longitude,
                                      @QueryParam("status") String status,
                                      @QueryParam("unlocode") String unlocode,
                                      @QueryParam("alternativeName") String alternativeName) {

        try {
            if (countryReference != 0 && subdivisionReference != 0 && Strings.isNullOrEmpty(standardName) && Strings.isNullOrEmpty(latitude) && Strings.isNullOrEmpty(longitude)
                  && Strings.isNullOrEmpty(status) &&  Strings.isNullOrEmpty(unlocode)
                  && Strings.isNullOrEmpty(alternativeName)) {
                return persistenceLayer.getAllLocation();
            } else {
                final Location location = buildLocation(countryReference, subdivisionReference, standardName, latitude, longitude, status, unlocode, alternativeName);
                System.out.println("Works" + location.getCountryReference());

                return persistenceLayer.getLocation(location);
            }
        } catch (Exception e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    private Location buildLocation(int countryReference, int subdivisionReference, String standardName, String latitude, String longitude, String status, String UNLOCCODE, String alternativeName) {

        List<GeographyIdentifier<LocationIdentifierType>> identifiers = new ArrayList<>();

        if (!Strings.isNullOrEmpty(UNLOCCODE)) {
            GeographyIdentifier<LocationIdentifierType> ISOAlpha2Identifier  = new GeographyIdentifier<>();
            ISOAlpha2Identifier.setType(LocationIdentifierType.UNLOCODE);
            ISOAlpha2Identifier.setValue(UNLOCCODE);
            identifiers.add(ISOAlpha2Identifier);
        }

        List<Aka> akas = new ArrayList<>();

        if (!Strings.isNullOrEmpty(alternativeName)) {
            Aka aka = new Aka();
            aka.setValue(alternativeName);
            akas.add(aka);
        }

        Integer subDivRef = null;

        if (subdivisionReference != 0) {
            subDivRef = subdivisionReference;
        }

        return Location.builder().countryReference(countryReference).subdivisionReference(subDivRef).standardName(standardName).latitude(latitude).longitude(longitude)
              .status(status).identifiers(identifiers).aka(akas).build();
    }
}
