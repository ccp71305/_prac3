package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.services.PartnerCustomLocationService;
import lombok.extern.slf4j.Slf4j;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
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
            return partnerCustomLocationService.addPartnerCustomLocation(partnerCustomLocationRequest, loggedInUser.getName());
        }catch (IllegalArgumentException iex) {
            throw new WebApplicationException(iex.getMessage(), Response.Status.BAD_REQUEST);
        }

    }

    @DELETE
    @Timed
    @Path("/{inttracompanyid}/{customlocationid}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deletePartnerCustomLocation(@Context SecurityContext securityContext, @PathParam("inttracompanyid") int inttraCompanyId, @PathParam("customlocationid") int customLocationId) {
        InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
        partnerCustomLocationService.deletePartnerCustomLocation(inttraCompanyId, customLocationId, loggedInUser.getName());
    }

    @GET
    @Timed
    @Path("/{inttracompanyid}")
    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(@PathParam("inttracompanyid") String inttraCompanyId) {
        return partnerCustomLocationService.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
    }

    @GET
    @Timed
    public Optional<CustomLocation> getCustomLocation(@NotNull @QueryParam("inttracompanyid") List<String> inttraCompanyIdList, @QueryParam("unloccode") String unlocCode) {
        try {
            return partnerCustomLocationService.getCustomLocation(inttraCompanyIdList, unlocCode);
        }catch (IllegalArgumentException iex) {
            throw new WebApplicationException(iex.getMessage(), Response.Status.BAD_REQUEST);
        }

    }

}
