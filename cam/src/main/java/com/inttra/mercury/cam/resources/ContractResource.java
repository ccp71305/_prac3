package com.inttra.mercury.cam.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.model.Contract;
import com.inttra.mercury.cam.service.ContractService;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.*;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.Date;
import java.util.List;

@Path("/contract")
@Slf4j
public class ContractResource {

    private ContractService contractService;

    @Inject
    public ContractResource(ContractService contractService) {
        this.contractService = contractService;
    }

    @GET
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@Context SecurityContext securityContext) {
        User user = (User) securityContext.getUserPrincipal();
        List<Contract> contracts = contractService.getAllContract(user.getUserId());
        return Response.status(Response.Status.OK).entity(contracts).build();
    }

    @GET
    @Path("{contractNumber}/{effectiveFrom}/{effectiveUntil}")
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response get(@Context SecurityContext securityContext,
                        @PathParam("contractNumber") String contractNumber,
                        @PathParam("effectiveFrom") Long effectiveFrom,
                        @PathParam("effectiveUntil") Long effectiveUntil) {
        User user = (User) securityContext.getUserPrincipal();
        Contract contract = contractService.getContract(Long.valueOf(contractNumber), new Date(effectiveFrom),
                new Date(effectiveUntil), user.getUserId());
        return Response.status(Response.Status.OK).entity(contract).build();
    }

    @PUT
    @Timed
    @Consumes(MediaType.APPLICATION_JSON)
    public Response save(@Context SecurityContext securityContext, Contract contract) {
        if (!isValidContract(contract)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        User user = (User) securityContext.getUserPrincipal();
        contractService.saveContract(contract, user.getUserId());
        return Response.status(Response.Status.OK).build();
    }

    @DELETE
    @Path("{contractNumber}/{effectiveFrom}/{effectiveUntil}")
    @Timed
    public Response delete(@Context SecurityContext securityContext,
                           @PathParam("contractNumber") String contractNumber,
                           @PathParam("effectiveFrom") Long effectiveFrom,
                           @PathParam("effectiveUntil") Long effectiveUntil) {

        contractService.deleteContract(Long.valueOf(contractNumber), new Date(effectiveFrom), new Date(effectiveUntil));
        return Response.status(Response.Status.OK).build();
    }

    private boolean isValidContract(Contract contract) {
        if (Strings.isNullOrEmpty(contract.getCarrierName())
                || contract.getContractNumber() == null
                || contract.getEffectiveFrom() == null
                || contract.getEffectiveUntil() == null
                || contract.getCommitments().size() == 0) {
            return false;
        } else {
            return true;
        }
    }
}
