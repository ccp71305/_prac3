package com.inttra.mercury.cam.contract.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import lombok.extern.slf4j.Slf4j;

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
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Path("/contract")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ContractResource {

    private ContractService contractService;

    @Inject
    public ContractResource(ContractService contractService) {
        this.contractService = contractService;
    }

    @GET
    @Path("all")
    @Timed
    public List<Contract> getAll(@Context SecurityContext securityContext) {
        User user = (User) securityContext.getUserPrincipal();
        //TODO: get global participant id instead of company id
        List<Contract> contracts = contractService.getAllContract(user.getCompanyId());
        return contracts;
    }

    @GET
    @Path("/{contractNumber}")
    public Contract getById(@Context SecurityContext securityContext,
                            @PathParam("contractNumber") String contractNumber,
                            @QueryParam("effectiveFrom") String effectiveFrom,
                            @QueryParam("effectiveUntil") String effectiveUntil) {

        DateTimeFormatter dtf = DateTimeFormatter.ISO_DATE;

        LocalDate effectiveFromDt = null;
        if (effectiveFrom != null) {
            effectiveFromDt = LocalDate.parse(effectiveFrom, dtf);
        }

        LocalDate effectiveUntilDt = null;
        if (effectiveUntil != null) {
            effectiveUntilDt = LocalDate.parse(effectiveUntil);
        }

        User user = (User) securityContext.getUserPrincipal();
        return contractService.getContractById(contractNumber, effectiveFromDt, effectiveUntilDt, user.getCompanyId());
    }

    @POST
    @Timed
    public Contract save(@Context SecurityContext securityContext, Contract contract) {
        if (isInvalidContract(contract)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        User user = (User) securityContext.getUserPrincipal();
        //TODO: get global participant id instead of company id
        return contractService.saveContract(contract, user.getCompanyId());
    }

    @DELETE
    @Timed
    public void delete(@Context SecurityContext securityContext,
                       @QueryParam("contractNumber") String contractNumber,
                       @QueryParam("effectiveFrom") String effectiveFrom,
                       @QueryParam("effectiveUntil") String effectiveUntil) {

        User user = (User) securityContext.getUserPrincipal();
        //TODO: get global participant id instead of company id

        DateTimeFormatter dtf = DateTimeFormatter.ISO_DATE;

        LocalDate effectiveFromDt = null;
        if (effectiveFrom != null) {
            effectiveFromDt = LocalDate.parse(effectiveFrom, dtf);
        }

        LocalDate effectiveUntilDt = null;
        if (effectiveUntil != null) {
            effectiveUntilDt = LocalDate.parse(effectiveUntil);
        }

        contractService.deleteContract(contractNumber, effectiveFromDt,
                effectiveUntilDt, user.getCompanyId());
    }

    private boolean isInvalidContract(Contract contract) {
        return contract.getCarrierParticipantId() <= 0
                || Strings.isNullOrEmpty(contract.getContractNumber())
                || contract.getCommitments() == null
                || contract.getCommitments().isEmpty();
    }
}
