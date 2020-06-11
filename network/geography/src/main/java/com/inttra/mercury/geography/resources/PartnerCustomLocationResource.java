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
import org.apache.ibatis.exceptions.PersistenceException;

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
            return partnerCustomLocationService.addPartnerCustomLocation(partnerCustomLocationRequest, loggedInUser.getName());
        } catch (Exception e) {
            log.error("Exception while adding partnerCustomLocation ", e);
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
                return partnerCustomLocationService.updatePartnerCustomLocation(partnerCustomLocationRequest, loggedInUser.getName());
            } else {
                throw new WebApplicationException(Response.Status.BAD_REQUEST);
            }
        } catch (WebApplicationException wae) {
            log.error("Exception while updating partnerCustomLocation ", wae);
            throw new WebApplicationException(wae.getResponse().getStatus());
        }
        catch (Exception e) {
            log.error("Exception while udpdating partnerCustomLocation ", e);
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
        } catch (Exception e) {
            log.error("Exception while delete partnerCustomLocation ", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Timed
    @Path("/{inttracompanyid}")
    public List<CustomLocation> getAllCustomLocationsByInttraCompanyId(@PathParam("inttracompanyid") String inttraCompanyId) {
        try {
            return partnerCustomLocationService.getAllCustomLocationsByInttraCompanyId(inttraCompanyId);
        } catch (Exception e) {
            log.error("Exception while getAllCustomLocationsByInttraCompanyId ", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

    @GET
    @Timed
    public CustomLocation getCustomLocation(@QueryParam("inttracompanyids") String inttraCompanyIds, @QueryParam("unloccode") String unlocCode) {
        try {
            return partnerCustomLocationService.getCustomLocation(inttraCompanyIds, unlocCode);
        } catch (Exception e) {
            log.error("Exception while getCustomLocation ", e);
            throw new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR);
        }
    }

}
