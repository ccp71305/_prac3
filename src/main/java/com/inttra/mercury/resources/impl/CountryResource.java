package com.inttra.mercury.resources.impl;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.model.country.Country;
import com.inttra.mercury.persistence.ICountryDao;
import com.inttra.mercury.resources.ICountryResource;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.UUID;


/**
 */
@Singleton
@Path("/network/reference/countries")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class CountryResource implements ICountryResource {

  private final ICountryDao persistenceLayer;

  @Inject
  public CountryResource(ICountryDao persistenceLayer) {
    this.persistenceLayer = persistenceLayer;
  }


  /**
   * {@inheritDoc}
   */
  @POST
  public Country addNewCountry(Country country) {
    try {
      return persistenceLayer.addNewCountry(country);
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
  public Country getCountryByGuid(@PathParam("guid") UUID guid) {
    try {
      return persistenceLayer.getCountryByGuid(guid);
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
  public Country getCountry(@QueryParam("standardName") String standardName) {
    try {
      return persistenceLayer.getCountry(standardName);
    } catch (IOException e) {
      e.printStackTrace();
      // TODO: Handle this.
      return null;
    }
  }
}
