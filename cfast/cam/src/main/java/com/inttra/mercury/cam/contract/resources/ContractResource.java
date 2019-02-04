package com.inttra.mercury.cam.contract.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.contract.exceptions.AccountIsNotFoundException;
import com.inttra.mercury.cam.contract.exceptions.CannotAddContractException;
import com.inttra.mercury.cam.contract.exceptions.CannotEditContractException;
import com.inttra.mercury.cam.contract.exceptions.CarrierIsNotConnectedException;
import com.inttra.mercury.cam.contract.exceptions.ContractAlreadyExistsException;
import com.inttra.mercury.cam.contract.exceptions.ContractAssociationExistsException;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.resources.HttpStatus;
import io.dropwizard.jersey.jsr310.LocalDateParam;
import io.swagger.annotations.Api;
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
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Path("/contracts")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Contract API")
public class ContractResource {
    private final TenantContextFactory tenantContextFactory;
    private final ContractService contractService;

    @Inject
    public ContractResource(TenantContextFactory tenantContextFactory, ContractService contractService) {
        this.tenantContextFactory = tenantContextFactory;
        this.contractService = contractService;
    }

    @GET
    @Timed
    public List<Contract> getAll(@Context SecurityContext securityContext,
                                 @QueryParam("fetchAssociation") Optional<Boolean> optionalFetchAssociation) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            final boolean fetchAssociation = optionalFetchAssociation.orElse(false);
            return contractService.getAllContracts(tenantContext, fetchAssociation);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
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
        Optional<Contract> contractByIdOptional = contractService.getContractById(contractNumber, effectiveFromDt, effectiveUntilDt, user.getCompanyId());
        return contractByIdOptional.orElse(null); //TODO: use optional once UI is ready to handle 404
    }

    @POST
    @Timed
    @RolesAllowed({"CONTRACT_EDIT"})
    public Contract save(@Context SecurityContext securityContext, @Valid Contract contract) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            return contractService.saveContract(tenantContext, contract);
        } catch (NetworkParticipantNotFoundException | ContractAlreadyExistsException | CannotAddContractException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        } catch (CarrierIsNotConnectedException | AccountIsNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY);
        }
    }

    @PUT
    @Timed
    @RolesAllowed({"CONTRACT_EDIT"})
    public Contract update(@Context SecurityContext securityContext, @Valid Contract contract) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            return contractService.updateContract(tenantContext, contract);
        } catch (NetworkParticipantNotFoundException | CannotEditContractException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        } catch (CarrierIsNotConnectedException | AccountIsNotFoundException e) {
            throw new WebApplicationException(e.getMessage(), HttpStatus.UNPROCESSABLE_ENTITY);
        } catch (StaleDataException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.CONFLICT);
        }
    }

    @DELETE
    @Timed
    @Path("/{contractNumber}")
    @RolesAllowed({"CONTRACT_EDIT"})
    public void deleteById(@Context SecurityContext securityContext,
                               @PathParam("contractNumber") String contractNumber,
                               @QueryParam("effectiveFrom") Optional<LocalDateParam> effectiveFrom,
                               @QueryParam("effectiveUntil") Optional<LocalDateParam> effectiveUntil) {

        final User user = (User) securityContext.getUserPrincipal();
        final LocalDate effectiveFromDt = effectiveFrom.map(LocalDateParam::get).orElse(null);
        final LocalDate effectiveUntilDt = effectiveUntil.map(LocalDateParam::get).orElse(null);

        try {
            contractService.deleteContract(contractNumber, effectiveFromDt, effectiveUntilDt, user.getCompanyId());
        } catch (NetworkParticipantNotFoundException | ContractAssociationExistsException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}
