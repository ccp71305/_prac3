package com.inttra.mercury.globalcompany.resource;


import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.InttraPrincipal;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.globalcompany.model.GlobalCompany;
import com.inttra.mercury.globalcompany.service.GlobalCompanyService;
import com.inttra.mercury.networkparticipant.model.NetworkParticipant;
import com.inttra.mercury.networkparticipant.service.NetworkParticipantService;

import jakarta.annotation.security.RolesAllowed;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Singleton
@Path("/globalcompany")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class GlobalCompanyResource {

    private GlobalCompanyService globalCompanyService;
    private NetworkParticipantService networkParticipantService;
    @Inject
    public GlobalCompanyResource(GlobalCompanyService service, NetworkParticipantService networkParticipantService) {
        this.globalCompanyService = service;
        this.networkParticipantService = networkParticipantService;
    }

    private static final String GLOBAL_COMPANY_EMPTY_NAME_MSG = "Global Company Name value cannot be empty";
    private static final String GLOBAL_COMPANY_ID_NOT_FOUND_MSG = "Global Company Id not found";


    @GET
    @Timed
    @Path("/search")
    public List<GlobalCompany> getGlobalCompanies(@QueryParam("name") String name) {
        if (Strings.isNullOrEmpty(name.trim())) {
            throw new WebApplicationException(GLOBAL_COMPANY_EMPTY_NAME_MSG, Response.Status.BAD_REQUEST);
        } else {
            return globalCompanyService.getGlobalCompanies(name);
        }
    }


    @GET
    @Timed
    @Path("/{id}")
    // Allowed for all LoggedIn users
    public GlobalCompany get(@PathParam("id") int id) {
        Optional<GlobalCompany> globalCompany = globalCompanyService.getById(id);
        return globalCompany.orElseThrow(
                () -> new WebApplicationException(GLOBAL_COMPANY_ID_NOT_FOUND_MSG, Response.Status.NOT_FOUND));
    }


    @POST
    @Timed
    @RolesAllowed({"NETWORK_ADMIN"})
    public GlobalCompany addGlobalCompany(@Context SecurityContext context, @Valid GlobalCompany newGlobalCompany) {
        if (Strings.isNullOrEmpty(newGlobalCompany.getGlobalCompanyName().trim())) {
            throw new WebApplicationException(GLOBAL_COMPANY_EMPTY_NAME_MSG, Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
            newGlobalCompany.setLastModifiedBy(actor.calcFullName());
            User user = (User)context.getUserPrincipal();
            newGlobalCompany.setLegacyUserId(user.getLegacyUserId());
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
            throw new WebApplicationException(GLOBAL_COMPANY_EMPTY_NAME_MSG, Response.Status.BAD_REQUEST);
        } else {
            InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
            changedGlobalCompany.setLastModifiedBy(actor.calcFullName());
            changedGlobalCompany.setId(globalCompanyId);
            User user = (User)context.getUserPrincipal();
            changedGlobalCompany.setLegacyUserId(user.getLegacyUserId());
            Optional<GlobalCompany> globalCompany = globalCompanyService.update(changedGlobalCompany);
            return globalCompany.orElseThrow(
                    () -> new WebApplicationException(Response.Status.INTERNAL_SERVER_ERROR));
        }
    }

    @PUT
    @Timed
    @Path("assign/{participantid}/{id}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void mapGlobalCompany(@Context SecurityContext context,
                                             @PathParam("id") int globalCompanyId, @PathParam("participantid") int participantId) {
            Optional<NetworkParticipant> networkParticipant = networkParticipantService.getNetworkParticipantById(participantId);
            if(!networkParticipant.isEmpty()){
                NetworkParticipant participantOld = networkParticipant.get();
                InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
                User user = (User)context.getUserPrincipal();
                NetworkParticipant participantNew = NetworkParticipant.builder()
                        .id(participantOld.getId()).globalId(String.valueOf(globalCompanyId))
                        .inttraCompanyId(participantOld.getInttraCompanyId())
                        .lastModifiedBy(String.valueOf(user.getLegacyUserId())).lastModifiedDateUtc(new Date()).build();
                globalCompanyService.mapGlobalCompany(participantOld,participantNew);
            }else{
                throw new WebApplicationException("Company not found", Response.Status.NOT_FOUND);
            }
    }

    @PUT
    @Timed
    @Path("unassign/{participantid}")
    @RolesAllowed({"NETWORK_ADMIN"})
    public void unMapGlobalCompany(@Context SecurityContext context,
                                 @PathParam("participantid") int participantId) {
        Optional<NetworkParticipant> networkParticipant = networkParticipantService.getNetworkParticipantById(participantId);
        if(!networkParticipant.isEmpty()){
            NetworkParticipant participantOld = networkParticipant.get();
            InttraPrincipal actor = (InttraPrincipal) context.getUserPrincipal();
            User user = (User)context.getUserPrincipal();
            NetworkParticipant participantNew = NetworkParticipant.builder()
                    .id(participantOld.getId()).globalId(null)
                    .inttraCompanyId(participantOld.getInttraCompanyId())
                    .lastModifiedBy(String.valueOf(user.getLegacyUserId())).lastModifiedDateUtc(new Date()).build();
            globalCompanyService.mapGlobalCompany(participantOld,participantNew);
        }else{
            throw new WebApplicationException("Company not found", Response.Status.NOT_FOUND);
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
            throw new WebApplicationException(GLOBAL_COMPANY_ID_NOT_FOUND_MSG, Response.Status.NOT_FOUND);
        }
    }

}
