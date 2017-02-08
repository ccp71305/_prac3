package com.inttra.mercury.resources.impl;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.location.Location;
import com.inttra.mercury.persistence.ILocationDao;
import com.inttra.mercury.resources.ILocationResource;
import java.io.IOException;
import java.util.Set;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;


/**
 * Singleton instance of the web service that fetches INetworkParticipant entities by UUID.
 *
 * <p>Is bound to the path "/location/{uuid}", where uuid is the UUID of the desired
 * resource.</p>
 */
@Singleton
@Path("/network/reference/locations")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class LocationResource implements ILocationResource {

  private final ILocationDao persistenceLayer;

  @Inject
  public LocationResource(ILocationDao persistenceLayer) {
    this.persistenceLayer = persistenceLayer;
  }

  /**
   * {@inheritDoc}
   */
  @POST
  @Timed
  public Location addNewLocation(Location location) {
    try {
      return persistenceLayer.addNewLocation(location);
    } catch (IOException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    }
  }

  /**
   * {@inheritDoc}
   */
  @POST
  @Timed
  @Path("/{id}")
  public Location updateExistingLocation(
      Location location,
      @PathParam("id") String id) {
    try {
      return persistenceLayer.updateExistingLocation(id, location);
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
  @Timed
  @Path("/{id}")
  public Location getLocationById(@PathParam("id") String id) {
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
  @Timed
  public Set<Location> getLocations(
      @QueryParam("standardName") String standardName,
      @QueryParam("perPage") Integer perPage,
      @QueryParam("sort") String sort,
      @QueryParam("countryReference") String countryReference) {
    try {
      return persistenceLayer.getLocations(standardName, perPage, sort, countryReference);
    } catch (IOException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    }
  }
}
