package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.Geography;
import com.inttra.mercury.geography.model.Location;
import com.inttra.mercury.geography.model.LocationIdentifierType;
import com.inttra.mercury.geography.persistence.GeographyDao;
import com.inttra.mercury.geography.persistence.LocationDao;
import com.inttra.mercury.model.Aka;
import com.inttra.mercury.model.Identifier;
import io.dropwizard.validation.Validated;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.awt.geom.GeneralPath;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


/**
 * {@inheritDoc}
 */
@Singleton
@Path("/network/reference/geography")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GeographyResource {

    private final GeographyDao persistenceLayer;

    @Inject
    public GeographyResource(GeographyDao persistenceLayer) {
        this.persistenceLayer = persistenceLayer;
    }

    /**
     * {@inheritDoc}
     */
    @GET
    @Timed
    public List<Geography> getGeography(@QueryParam("standardName") String standardName,
                                       @QueryParam("status") String status,
                                       @QueryParam("ISO3166Alpha2") String ISO3166Alpha2,
                                       @QueryParam("ISO3166Alpha3") String ISO3166Alpha3,
                                       @QueryParam("ISO3166Alpha5") String ISO3166Alpha5,
                                       @QueryParam("alternativeName") String alternativeName) {

        try {
            if (Strings.isNullOrEmpty(standardName) && Strings.isNullOrEmpty(status) &&  Strings.isNullOrEmpty(ISO3166Alpha2)
                  &&  Strings.isNullOrEmpty(ISO3166Alpha3) &&  Strings.isNullOrEmpty(ISO3166Alpha5) && Strings.isNullOrEmpty(alternativeName)) {
                return persistenceLayer.getAllGeography();
            } else {
                return persistenceLayer.getGeography(buildGeography(standardName, status, ISO3166Alpha2, ISO3166Alpha3, ISO3166Alpha5, alternativeName));
            }
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    private Geography buildGeography(String standardName, String status, String ISO3166Alpha2, String ISO3166Alpha3, String ISO3166Alpha5, String alternativeName) {

        List<Identifier<LocationIdentifierType>> identifiers = new ArrayList<>();

        if (!Strings.isNullOrEmpty(ISO3166Alpha2)) {
            Identifier<LocationIdentifierType> ISOAlpha2Identifier  = new Identifier();
            ISOAlpha2Identifier.setType(LocationIdentifierType.ISO3166Alpha2);
            ISOAlpha2Identifier.setValue(ISO3166Alpha2);
            identifiers.add(ISOAlpha2Identifier);
        }

        if (!Strings.isNullOrEmpty(ISO3166Alpha3)) {
            Identifier<LocationIdentifierType> ISOAlpha2Identifier  = new Identifier();
            ISOAlpha2Identifier.setType(LocationIdentifierType.ISO3166Alpha3);
            ISOAlpha2Identifier.setValue(ISO3166Alpha3);
            identifiers.add(ISOAlpha2Identifier);
        }

        if (!Strings.isNullOrEmpty(ISO3166Alpha5)) {
            Identifier<LocationIdentifierType> ISOAlpha2Identifier  = new Identifier();
            ISOAlpha2Identifier.setType(LocationIdentifierType.ISO3166Alpha5);
            ISOAlpha2Identifier.setValue(ISO3166Alpha5);
            identifiers.add(ISOAlpha2Identifier);
        }

        return Geography.builder().locationName(standardName).status(status).identifiers(identifiers).build();
    }
}
