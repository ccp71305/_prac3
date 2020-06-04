package com.inttra.mercury.geography.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.geography.model.CustomLocationIdentifier;
import com.inttra.mercury.geography.model.PartnerCustomLocation;
import com.inttra.mercury.geography.model.PartnerCustomLocationMapping;
import com.inttra.mercury.geography.services.CustomLocationIdentifierService;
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
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.IOException;

@Singleton
@Path("/reference/geography/custom")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Slf4j
public class CustomLocationResource {

    private final CustomLocationIdentifierService customLocationIdentifierService;
    private final PartnerCustomLocationService partnerCustomLocationService;

    @Inject
    public CustomLocationResource(CustomLocationIdentifierService customLocationIdentifierService, PartnerCustomLocationService partnerCustomLocationService) {
        this.customLocationIdentifierService = customLocationIdentifierService;
        this.partnerCustomLocationService = partnerCustomLocationService;
    }

    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public CustomLocationIdentifier addCustomLocationIdentifier(@Valid CustomLocationIdentifier customLocationIdentifier) {
        try {
            return customLocationIdentifierService.addCustomLocationIdentifier(customLocationIdentifier);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @PUT
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public CustomLocationIdentifier updateCustomLocation(@Valid CustomLocationIdentifier customLocationIdentifier, @PathParam("id") int id) {
        try {
            if (id == customLocationIdentifier.getId()) {
                return customLocationIdentifierService.updateCustomLocationIdentifier(customLocationIdentifier);
            } else {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteCustomLocation(@PathParam("id") int id) {
        try {
            customLocationIdentifierService.deleteCustomLocationIdentifier(id);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @GET
    @Timed
    public CustomLocationIdentifier getCustomLocation(@QueryParam("id") int id,
                                                      @QueryParam("unlocode") String unloCode) {
        try {
            return customLocationIdentifierService.getCustomLocationIdentifier(buildCustomLocation(id, unloCode));
        } catch (Exception e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    private CustomLocationIdentifier buildCustomLocation(int id, String unloCode) {
        return CustomLocationIdentifier.builder().id(id).unloCode(unloCode).build();
    }

    @POST
    @Timed
    @Path("/partnerlocation")
    @RolesAllowed({"NETWORK_ADMIN"})
    public PartnerCustomLocation addPartnerLocation(@Valid PartnerCustomLocation partnerCustomLocation) {
        try {
            return partnerCustomLocationService.addPartnerCustomLocation(partnerCustomLocation);
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @PUT
    @Timed
    @Path("/partnerlocation/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public PartnerCustomLocation updatePartnerCustomLocation(@Valid PartnerCustomLocation partnerCustomLocation, @PathParam("id") int id) {
        try {
            if (id == partnerCustomLocation.getId()) {
                return partnerCustomLocationService.updatePartnerCustomLocation(partnerCustomLocation);
            } else {
                throw new WebApplicationException(Response.Status.NOT_FOUND);
            }
        } catch (IOException e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @DELETE
    @Timed
    @Path("/partnerlocation/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deletePartnerLocation(@PathParam("id") int id) {
        try {
            partnerCustomLocationService.deletePartnerCustomLocation(id);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @GET
    @Timed
    @Path("/partnerlocation/{id}")
    public PartnerCustomLocation getPartnerCustomLocation(@PathParam("id") int id) {
        try {
            return partnerCustomLocationService.getPartnerCustomLocation(id);
        } catch (Exception e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }

    @GET
    @Timed
    @Path("/partnerlocation")
    public PartnerCustomLocationMapping getPartnerCustomLocationMapping(@QueryParam("inttracompanyid") String inttraComapnyId, @QueryParam("unlocode") String unloCode) {
        try {
            return partnerCustomLocationService.getPartnerCustomLocationMapping(inttraComapnyId, unloCode);
        } catch (Exception e) {
            e.printStackTrace();
            // TODO: Handle this.
            return null;
        }
    }


}
