package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.services.CustomLocationService;
import com.inttra.mercury.geography.services.PartnerCustomLocationService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.PUT;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.io.IOException;

@Singleton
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
        try {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            customLocation.setCreatedBy(loggedInUser.getName());
            customLocation.setLastModifiedBy(loggedInUser.getName());
            return customLocationService.addCustomLocation(customLocation);
        } catch (Exception e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @PUT
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public CustomLocation updateCustomLocation(@Context SecurityContext securityContext, @Valid CustomLocation customLocation, @PathParam("id") int id) {
        try {
            if (id == customLocation.getId()) {
                InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
                customLocation.setCreatedBy(loggedInUser.getName());
                customLocation.setLastModifiedBy(loggedInUser.getName());
                return customLocationService.updateCustomLocation(customLocation);
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteCustomLocation(@Context SecurityContext securityContext, @PathParam("id") int id) {
        try {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            customLocationService.deleteCustomLocation(CustomLocation.builder().id(id).lastModifiedBy(loggedInUser.getName()).build());
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Timed
    public CustomLocation getCustomLocation(@QueryParam("id") int id,
                                            @QueryParam("unloccode") String unlocCode) {
        try {
            return customLocationService.getCustomLocation(buildCustomLocation(id, unlocCode));
        } catch (Exception e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    private CustomLocation buildCustomLocation(int id, String unlocCode) {
        return CustomLocation.builder().id(id).unlocCode(unlocCode).build();
    }

}
