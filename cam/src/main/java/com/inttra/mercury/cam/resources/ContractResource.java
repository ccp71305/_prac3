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
import java.util.Optional;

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
    public Response getAll(@Context SecurityContext securityContext) {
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
        Optional<Contract> optionalContract = contractService.getContract(Long.valueOf(contractNumber), new Date(effectiveFrom),
                new Date(effectiveUntil), user.getUserId());
        if (optionalContract.isPresent()) {
            return Response.status(Response.Status.OK).entity(optionalContract.get()).build();
        } else {
            return Response.status(Response.Status.OK).build();
        }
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

        User user = (User) securityContext.getUserPrincipal();
        contractService.deleteContract(Long.valueOf(contractNumber), new Date(effectiveFrom),
                new Date(effectiveUntil), user.getUserId());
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
