package com.inttra.mercury.cam.contract.resources;

import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.service.ContractImportService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.excel.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.resources.HttpStatus;
import io.swagger.annotations.Api;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.BadRequestException;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;

@Singleton
@Path("/contracts/import")
@Slf4j
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Contract Import API")
public class ContractImportResource {
    private final TenantContextFactory tenantContextFactory;
    private final ContractImportService contractImportService;

    @Inject
    public ContractImportResource(TenantContextFactory tenantContextFactory, @NonNull ContractImportService contractImportService) {
        this.tenantContextFactory = tenantContextFactory;
        this.contractImportService = contractImportService;
    }

    @POST
    @RolesAllowed({"CONTRACT_EDIT"})
    public Response importContracts(@Context SecurityContext securityContext,
                                    @Valid ExcelWorkbook workbook) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            ImportResult importResult = contractImportService.importContracts(workbook, tenantContext);
            if (importResult.getValidationErrors().isEmpty()) {
                return Response.status(Response.Status.OK).entity(importResult).build();
            }
            return Response.status(HttpStatus.UNPROCESSABLE_ENTITY).entity(importResult).build();

        } catch (NetworkParticipantNotFoundException | ExcelRowsThresholdExceeded e) {
            throw new BadRequestException(e.getMessage(), e);
        }
    }
}
