package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.services.CustomLocationService;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Path("/reference/geography/custom")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CustomLocationResource {

    private final CustomLocationService customLocationService;

    @Inject
    public CustomLocationResource(CustomLocationService customLocationService) {
        this.customLocationService = customLocationService;
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public CustomLocation addCustomLocation(@Context SecurityContext securityContext, @Valid CustomLocation customLocation) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        customLocation.setCreatedBy(loggedInUser.getName());
        customLocation.setLastModifiedBy(loggedInUser.getName());
        try {
            return customLocationService.addCustomLocation(customLocation);
        }catch (IllegalArgumentException iex) {
            throw new WebApplicationException(iex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public CustomLocation updateCustomLocation(@Context SecurityContext securityContext, @Valid CustomLocation customLocation, @PathParam("id") int id) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        customLocation.setLastModifiedBy(loggedInUser.getName());
        return customLocationService.updateCustomLocation(customLocation, id);
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteCustomLocation(@Context SecurityContext securityContext, @PathParam("id") int id) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        customLocationService.deleteCustomLocation(id, loggedInUser.getName());
    }

    @GET
    @Timed
    @Path("/{unloccode}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public Optional<CustomLocation> getCustomLocation(@PathParam("unloccode") String unlocCode) {
        return customLocationService.getCustomLocation(unlocCode);
    }

    @GET
    @Timed
    public List<CustomLocation> getAllCustomLocations() {
        try {
            return customLocationService.getAllCustomLocations();
        }catch (IllegalArgumentException iex) {
            throw new WebApplicationException(iex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @Path("/search")
    public List<CustomLocation> getCustomLocationByName(@QueryParam("standardName") String standardName){
        if(standardName == null || standardName.length()==0){
            throw new WebApplicationException("Standard Name required", Response.Status.BAD_REQUEST);
        }
        try {
            return customLocationService.getCustomLocationsByName(standardName);
        }catch (IllegalArgumentException iex) {
            throw new WebApplicationException(iex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}
