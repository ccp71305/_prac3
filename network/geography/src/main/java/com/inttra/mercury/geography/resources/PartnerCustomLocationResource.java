package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.services.PartnerCustomLocationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Param;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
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
