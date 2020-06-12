package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.geography.model.CustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationRequest;
import com.inttra.mercury.geography.model.PartnerCustomLocationResponse;
import com.inttra.mercury.geography.services.PartnerCustomLocationService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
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
    public PartnerCustomLocationResponse addPartnerCustomLocation(@Context SecurityContext securityContext, @Valid PartnerCustomLocationRequest partnerCustomLocationRequest) {
        try {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            return partnerCustomLocationService.addPartnerCustomLocation(partnerCustomLocationRequest, loggedInUser.getName());
        } catch (WebApplicationException webex) {
            log.error("Exception while adding Partner CustomLocation ", webex);
            throw webex;
        } catch (Exception e) {
            log.error("Exception while adding Partner CustomLocation ", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deletePartnerCustomLocation(@Context SecurityContext securityContext, @PathParam("id") int id) {
        try {
            InttraPrincipal loggedInUser = (InttraPrincipal) securityContext.getUserPrincipal();
            partnerCustomLocationService.deletePartnerCustomLocation(id, loggedInUser.getName());
        } catch (WebApplicationException webex) {
            log.error("Exception while delete Partner CustomLocation ", webex);
            throw webex;
        } catch (Exception e) {
            log.error("Exception while delete Partner CustomLocation ", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Timed
    @Path("/{inttracompanyid}")
    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(@PathParam("inttracompanyid") String inttraCompanyId) {
        try {
            return partnerCustomLocationService.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
        } catch (WebApplicationException webex) {
            log.error("Exception while fetching all custom locations ", webex);
            throw webex;
        } catch (Exception e) {
            log.error("Exception while fetching all custom locations", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Timed
    public Optional<CustomLocation> getCustomLocation(@QueryParam("inttracompanyids") String inttraCompanyIds, @QueryParam("unloccode") String unlocCode) {
        try {
            return partnerCustomLocationService.getCustomLocation(inttraCompanyIds, unlocCode);
        } catch (WebApplicationException webex) {
            log.error("Exception while getting custom location ", webex);
            throw webex;
        } catch (Exception e) {
            log.error("Exception while getting custom location ", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

}
