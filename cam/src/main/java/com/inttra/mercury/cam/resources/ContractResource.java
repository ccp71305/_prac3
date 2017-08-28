package com.inttra.mercury.cam.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.model.Contract;
import com.inttra.mercury.cam.service.AddContractService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.PUT;
import javax.ws.rs.Consumes;
import javax.ws.rs.DELETE;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

@Path("/contract")
@Slf4j
public class ContractResource {

    private AddContractService addContractService;

    @Inject
    public ContractResource(AddContractService addContractService) {
        this.addContractService = addContractService;
    }

    @GET
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@Context SecurityContext securityContext) {
        return Response.status(Response.Status.OK).build();
    }

    @PUT
    @Timed
    @Consumes(MediaType.APPLICATION_JSON)
    public Response save(@Context SecurityContext securityContext, Contract contract) {
        return Response.status(Response.Status.OK).build();
    }

    @DELETE
    @Path("{id}")
    @Timed
    public Response delete(@Context SecurityContext securityContext, @PathParam("id") String id) {
        return Response.status(Response.Status.OK).build();
    }
}
