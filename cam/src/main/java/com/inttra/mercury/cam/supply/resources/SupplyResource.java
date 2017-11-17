package com.inttra.mercury.cam.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.HttpStatus;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.excel.ExcelRowsThresholdExceeded;
import com.inttra.mercury.cam.excel.ExcelWorkbook;
import com.inttra.mercury.cam.excel.ImportResult;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyImportService;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.BadRequestException;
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
import java.util.List;
import java.util.Optional;

@Path("/supplies")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SupplyResource {
    private final SupplyService supplyService;
    private final SupplyImportService supplyImportService;

    @Inject
    public SupplyResource(SupplyService supplyService, SupplyImportService supplyImportService) {
        this.supplyService = supplyService;
        this.supplyImportService = supplyImportService;
    }

    @GET
    @Path("/{id}")
    @Timed
    @RolesAllowed({"SUPPLY_VIEW"})
    public Optional<Supply> getSupply(@Context SecurityContext securityContext,
                            @PathParam("id") String supplyId) throws NetworkParticipantNotFoundException {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.findOne(user.getCompanyId(), supplyId);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @RolesAllowed({"SUPPLY_VIEW"})
    public List<Supply> getSupplies(@Context SecurityContext securityContext,
                                    @ValidYearAndWeek @QueryParam("from") Integer from,
                                    @ValidYearAndWeek @QueryParam("to") Integer to) throws NetworkParticipantNotFoundException {
        if (from > to) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.find(user.getCompanyId(), YearAndWeek.valueOf(from), YearAndWeek.valueOf(to));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @RolesAllowed({"SUPPLY_EDIT"})
    public List<Supply> saveSupplies(@Context SecurityContext securityContext, @Valid MultiSupply multiSupply) throws NetworkParticipantNotFoundException {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.save(user, multiSupply);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        } catch (ValidationException e) {
            throw new WebApplicationException(e.getMessage(), Response.Status.BAD_REQUEST);
        }
    }

    @PUT
    @Path("/{id}")
    @Timed
    @RolesAllowed({"SUPPLY_EDIT"})
    public Supply update(@Context SecurityContext securityContext,
                         @PathParam("id") String supplyId,
                         @Valid Supply supply) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.update(supplyId, supply, user);
        } catch (SupplyService.CannotEditSupplyException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @DELETE
    @Path("/{id}")
    @Timed
    @RolesAllowed({"SUPPLY_EDIT"})
    public void deleteById(@Context SecurityContext securityContext,
                           @PathParam("id") String supplyId) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            supplyService.delete(supplyId, user);
        } catch (SupplyService.CannotDeleteSupplyException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Path("/import")
    @RolesAllowed({"SUPPLY_EDIT"})
    public Response importSupplies(@Context SecurityContext securityContext,
                                    @Valid ExcelWorkbook workbook) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            ImportResult importResult = supplyImportService.importSupplies(workbook, user);
            if (importResult.getValidationErrors().isEmpty()) {
                return Response.status(Response.Status.OK).entity(importResult).build();
            }
            return Response.status(HttpStatus.UNPROCESSABLE_ENTITY).entity(importResult).build();

        } catch (NetworkParticipantNotFoundException | ExcelRowsThresholdExceeded e) {
            throw new BadRequestException(e.getMessage(), e);
        }
    }
}
