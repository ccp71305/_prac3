package com.inttra.mercury.cam.contract.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.contract.model.Contract;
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
    @Path("all")
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAll(@Context SecurityContext securityContext) {
        User user = (User) securityContext.getUserPrincipal();
        //TODO: get global participant id instead of company id
        List<Contract> contracts = contractService.getAllContract(user.getCompanyId());
        return Response.status(Response.Status.OK).entity(contracts).build();
    }

    @POST
    @Timed
    @Consumes(MediaType.APPLICATION_JSON)
    public Response save(@Context SecurityContext securityContext, Contract contract) {
        if (isInvalidContract(contract)) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        User user = (User) securityContext.getUserPrincipal();
        //TODO: get global participant id instead of company id
        contractService.saveContract(contract, user.getCompanyId());
        return Response.status(Response.Status.OK).build();
    }

    @DELETE
    @Timed
    public Response delete(@Context SecurityContext securityContext,
                           @QueryParam("contractNumber") String contractNumber,
                           @QueryParam("effectiveFrom") Long effectiveFrom,
                           @QueryParam("effectiveUntil") Long effectiveUntil) {

        User user = (User) securityContext.getUserPrincipal();
        //TODO: get global participant id instead of company id
        contractService.deleteContract(Long.valueOf(contractNumber), new Date(effectiveFrom),
                new Date(effectiveUntil), user.getCompanyId());
        return Response.status(Response.Status.OK).build();
    }

    private boolean isInvalidContract(Contract contract) {
        return Strings.isNullOrEmpty(contract.getCarrierName())
                || contract.getContractNumber() == 0
                || contract.getEffectiveFrom() == null
                || contract.getEffectiveUntil() == null
                || contract.getCommitments() == null
                || contract.getCommitments().isEmpty();
    }
}
