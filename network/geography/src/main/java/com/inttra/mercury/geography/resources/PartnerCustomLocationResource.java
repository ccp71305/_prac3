package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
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
import java.util.List;

@Singleton
@Path("/reference/geography/partnerlocation")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class PartnerCustomLocationResource {

    private final PartnerCustomLocationService partnerCustomLocationService;

    @Inject
    public PartnerCustomLocationResource(PartnerCustomLocationService partnerCustomLocationService) {
        this.partnerCustomLocationService = partnerCustomLocationService;
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public PartnerCustomLocation addPartnerCustomLocation(@Context SecurityContext securityContext, @Valid PartnerCustomLocationRequest partnerCustomLocationRequest) {
        try {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            partnerCustomLocationRequest.setUser(loggedInUser.getName());
            return partnerCustomLocationService.addPartnerCustomLocation(partnerCustomLocationRequest);
        } catch (IOException e) {
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @PUT
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public PartnerCustomLocation updatePartnerCustomLocation(@Context SecurityContext securityContext, @Valid PartnerCustomLocationRequest partnerCustomLocationRequest, @PathParam("id") int id) {
        try {
            if (id == partnerCustomLocationRequest.getId()) {
                InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
                partnerCustomLocationRequest.setUser(loggedInUser.getName());
                return partnerCustomLocationService.updatePartnerCustomLocation(partnerCustomLocationRequest);
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deletePartnerLocation(@Context SecurityContext securityContext, @PathParam("id") int id) {
        try {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            PartnerCustomLocationRequest partnerCustomLocationRequest = PartnerCustomLocationRequest.builder().id(id).user(loggedInUser.getName()).build();
            partnerCustomLocationService.deletePartnerCustomLocation(partnerCustomLocationRequest);
        } catch (IOException e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Timed
    public List<CustomLocation> getPartnerCustomLocation(@QueryParam("inttracompanyid") String inttraComapnyId, @QueryParam("unlocode") String unloCode) {
        try {
            return partnerCustomLocationService.getPartnerCustomLocationMapping(inttraComapnyId, unloCode);
        } catch (Exception e) {
            e.printStackTrace();
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

}
