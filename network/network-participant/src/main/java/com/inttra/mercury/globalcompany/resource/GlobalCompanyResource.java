package com.inttra.mercury.globalcompany.resource;


import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.service.GlobalCompanyService;

import javax.annotation.security.RolesAllowed;
import javax.validation.Valid;
import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/globalcompany")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GlobalCompanyResource {

    private GlobalCompanyService globalCompanyService;

    @Inject
    public GlobalCompanyResource(GlobalCompanyService service) {
        this.globalCompanyService = service;
    }


    @GET
    @Timed
    @Path("/search")
    public List<GlobalCompany> getGlobalCompanies(@QueryParam("name") String name) {
        return globalCompanyService.getGlobalCompanies(name);
    }


    @GET
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public GlobalCompany get(@PathParam("id") int id) {
       Optional<GlobalCompany> globalCompany = globalCompanyService.getById(id);
       return globalCompany.orElseThrow(
               () -> new WebApplicationException("Global Company Id not found", Response.Status.NOT_FOUND));
    }


    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public GlobalCompany addGlobalCompany(@Context SecurityContext context, @Valid GlobalCompany newGlobalCompany) {
        if (Strings.isNullOrEmpty(newGlobalCompany.getGlobalCompanyName().trim())) {
            throw new WebApplicationException("Global Company Name value cannot be empty", Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
            newGlobalCompany.setLastModifiedBy(actor.calcFullName());

            Optional<GlobalCompany> globalCompany = globalCompanyService.create(newGlobalCompany);
            return globalCompany.orElseThrow(
                    () -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
        }
    }


    @PUT
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public GlobalCompany updateGlobalCompany(@Context SecurityContext context, @Valid GlobalCompany changedGlobalCompany,
                                     @PathParam("id") int globalCompanyId) {
        if (Strings.isNullOrEmpty(changedGlobalCompany.getGlobalCompanyName().trim())) {
            throw new WebApplicationException("Global Company Name value cannot be empty", Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
            changedGlobalCompany.setLastModifiedBy(actor.calcFullName());
            changedGlobalCompany.setId(globalCompanyId);

            Optional<GlobalCompany> globalCompany = globalCompanyService.update(changedGlobalCompany);
            return globalCompany.orElseThrow(
                    () -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
        }
    }


    @DELETE
    @Timed
    @Path("/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void deleteGlobalCompany(@Context SecurityContext context, @PathParam("id") int globalCompanyId) {
        Optional<GlobalCompany> globalCompany = globalCompanyService.getById(globalCompanyId);

        if (globalCompany.isPresent()) {
            globalCompanyService.delete(globalCompanyId);
        } else {
            throw new WebApplicationException("Global Company Id not found", Response.Status.NOT_FOUND);
        }
    }

}
