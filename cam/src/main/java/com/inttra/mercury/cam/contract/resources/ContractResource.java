package com.inttra.mercury.cam.contract.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.exceptions.CannotEditContractException;
import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.contract.exceptions.NetworkParticipantNotFound;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import lombok.extern.slf4j.Slf4j;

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
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Path("/contract")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class ContractResource {

    private final ContractService contractService;

    @Inject
    public ContractResource(ContractService contractService) {
        this.contractService = contractService;
    }

    @GET
    @Path("all")
    @Timed
    public List<Contract> getAll(@Context SecurityContext securityContext) {
        final User user = (User) securityContext.getUserPrincipal();
        return contractService.getAllContracts(user.getCompanyId());
    }

    @GET
    @Path("/{contractNumber}")
    public Contract getById(@Context SecurityContext securityContext,
                            @PathParam("contractNumber") String contractNumber,
                            @QueryParam("effectiveFrom") Optional<LocalDateParam> effectiveFrom,
                            @QueryParam("effectiveUntil") Optional<LocalDateParam> effectiveUntil) {
        final User user = (User) securityContext.getUserPrincipal();
        final LocalDate effectiveFromDt = effectiveFrom.map(LocalDateParam::get).orElse(null);
        final LocalDate effectiveUntilDt = effectiveUntil.map(LocalDateParam::get).orElse(null);
        return contractService.getContractById(contractNumber, effectiveFromDt, effectiveUntilDt, user.getCompanyId());
    }

    @POST
    @Timed
    public Contract save(@Context SecurityContext securityContext, Contract contract) {
        if (isInvalidContract(contract)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return contractService.saveContract(contract, user.getCompanyId());
        } catch (NetworkParticipantNotFound | ContractAlreadyExistsException ex) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Timed
    public Contract update(@Context SecurityContext securityContext, Contract contract) {
        if (isInvalidContract(contract)) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return contractService.updateContract(contract, user.getCompanyId());
        } catch (NetworkParticipantNotFound | CannotEditContractException  ex) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    @DELETE
    @Timed
    public void delete(@Context SecurityContext securityContext,
                       @QueryParam("contractNumber") String contractNumber,
                       @QueryParam("effectiveFrom") Optional<LocalDateParam> effectiveFrom,
                       @QueryParam("effectiveUntil") Optional<LocalDateParam> effectiveUntil) {

        final User user = (User) securityContext.getUserPrincipal();
        final LocalDate effectiveFromDt = effectiveFrom.map(LocalDateParam::get).orElse(null);
        final LocalDate effectiveUntilDt = effectiveUntil.map(LocalDateParam::get).orElse(null);

        try {
            contractService.deleteContract(contractNumber, effectiveFromDt, effectiveUntilDt, user.getCompanyId());
        } catch (NetworkParticipantNotFound networkParticipantNotFound) {
            throw new WebApplicationException(Response.Status.BAD_REQUEST);
        }
    }

    private boolean isInvalidContract(Contract contract) {
        return contract.getCarrierParticipantId() <= 0
                || Strings.isNullOrEmpty(contract.getContractNumber())
                || contract.getCommitments() == null
                || contract.getCommitments().isEmpty();
    }
}
