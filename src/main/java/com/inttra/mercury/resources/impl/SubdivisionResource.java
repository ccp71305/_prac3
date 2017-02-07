package com.inttra.mercury.resources.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.subdivision.Subdivision;
import com.inttra.mercury.persistence.ISubdivisionDao;
import com.inttra.mercury.resources.ISubdivisionResource;
import java.io.IOException;
import java.util.UUID;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;


/**
 */
@Singleton
@Path("/network/reference/subdivisions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class SubdivisionResource implements ISubdivisionResource {

  private final ISubdivisionDao persistenceLayer;

  @Inject
  public SubdivisionResource(ISubdivisionDao persistenceLayer) {
    this.persistenceLayer = persistenceLayer;
  }


  /**
   * {@inheritDoc}
   */
  @POST
  public Subdivision addNewSubdivision(Subdivision country) {
    try {
      return persistenceLayer.addNewSubdivision(country);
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
  @Path("/{guid}")
  public Subdivision getSubdivisionByGuid(@PathParam("guid") UUID guid) {
    try {
      return persistenceLayer.getSubdivisionByGuid(guid);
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
  public Subdivision getSubdivision(@QueryParam("standardName") String standardName) {
    try {
      return persistenceLayer.getSubdivision(standardName);
    } catch (IOException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    }
  }
}
