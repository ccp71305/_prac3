package com.inttra.mercury.cam.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.cam.model.Contract;
import com.inttra.mercury.cam.service.ContractService;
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

    private ContractService contractService;

    @Inject
    public ContractResource(ContractService contractService) {
        this.contractService = contractService;
    }

    @GET
    @Path("{contractNumber}")
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@Context SecurityContext securityContext, @PathParam("contractNumber") String contractNumber) {
        Contract contract = contractService.getContract(Long.valueOf(contractNumber));
        return Response.status(Response.Status.OK).entity(contract).build();
    }

    @PUT
    @Timed
    @Consumes(MediaType.APPLICATION_JSON)
    public Response save(@Context SecurityContext securityContext, Contract contract) {
        contractService.saveContract(contract);
        return Response.status(Response.Status.OK).build();
    }

    @DELETE
    @Path("{contractNumber}")
    @Timed
    public Response delete(@Context SecurityContext securityContext, @PathParam("contractNumber") String id) {
        contractService.deleteContract(Long.valueOf(id));
        return Response.status(Response.Status.OK).build();
    }
}
