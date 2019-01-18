package com.inttra.mercury.cam.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.exceptions.StaleDataException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.core.tenant.TenantContextFactory;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.supply.exceptions.CannotDeleteSupplyException;
import com.inttra.mercury.cam.supply.exceptions.CannotEditSupplyException;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyHeader;
import com.inttra.mercury.cam.supply.service.MultiSupplySaveResult;
import com.inttra.mercury.cam.supply.service.SupplyHeaderSearchService;
import com.inttra.mercury.cam.supply.service.SupplySaveService;
import com.inttra.mercury.cam.supply.service.SupplyService;
import com.inttra.mercury.cam.supply.service.SupplyUpdater;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.NotNull;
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
@Api(value = "Supply API")
public class SupplyResource {
    private final TenantContextFactory tenantContextFactory;
    private final SupplyService supplyService;
    private final SupplySaveService supplySaveService;
    private final SupplyHeaderSearchService supplyHeaderSearchService;
    private final SupplyUpdater supplyUpdater;

    @Inject
    public SupplyResource(SupplyService supplyService,
                          TenantContextFactory tenantContextFactory,
                          SupplySaveService supplySaveService,
                          SupplyHeaderSearchService supplyHeaderSearchService,
                          SupplyUpdater supplyUpdater) {
        this.supplyService = supplyService;
        this.tenantContextFactory = tenantContextFactory;
        this.supplySaveService = supplySaveService;
        this.supplyHeaderSearchService = supplyHeaderSearchService;
        this.supplyUpdater = supplyUpdater;
    }

    @GET
    @Path("/{id}")
    @Timed
    @RolesAllowed({"SUPPLY_VIEW"})
    public Optional<Supply> getSupply(@Context SecurityContext securityContext,
                                      @PathParam("id") String supplyId) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            return supplyService.findOne(tenantContext, supplyId);
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @GET
    @Timed
    @RolesAllowed({"SUPPLY_VIEW"})
    public List<Supply> getSupplies(@Context SecurityContext securityContext,
                                    @ValidYearAndWeek @QueryParam("from") Integer from,
                                    @ValidYearAndWeek @QueryParam("to") Integer to) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        if (from > to) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }
        try {
            return supplyService.findRange(tenantContext, YearAndWeek.valueOf(from), YearAndWeek.valueOf(to));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @RolesAllowed({"SUPPLY_EDIT"})
    public MultiSupplySaveResult saveSupplies(@Context SecurityContext securityContext, @Valid MultiSupply multiSupply) throws NetworkParticipantNotFoundException {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            return supplySaveService.saveOrUpdateQuantity(tenantContext, multiSupply);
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
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            supply.setUniqueId(supplyId);
            return supplyUpdater.update(tenantContext, supply);
        } catch (CannotEditSupplyException ex) {
            throw new WebApplicationException(ex, Response.Status.BAD_REQUEST);
        } catch (StaleDataException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.CONFLICT);
        }
    }

    @DELETE
    @Path("/{id}")
    @Timed
    @RolesAllowed({"SUPPLY_EDIT"})
    public void deleteById(@Context SecurityContext securityContext,
                           @PathParam("id") String supplyId) {
        final TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        try {
            supplyService.delete(tenantContext, supplyId);
        } catch (CannotDeleteSupplyException ex) {
            throw new WebApplicationException(ex, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Path("/equivalent")
    @RolesAllowed({"SUPPLY_VIEW"})
    @ApiOperation("Returns equivalent supplies by given header and week range")
    public List<Supply> bulkLoadEquivalentSupplies(@Context SecurityContext securityContext,
                                                   @NotNull @Valid SupplyHeader supplyHeader,
                                                   @ValidYearAndWeek @QueryParam("from") Integer from,
                                                   @ValidYearAndWeek @QueryParam("to") Integer to) {
        TenantContext tenantContext = tenantContextFactory.from(securityContext.getUserPrincipal());
        if (from > to) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }
        return supplyHeaderSearchService.findSupplies(tenantContext, supplyHeader,
                YearAndWeek.valueOf(from), YearAndWeek.valueOf(to));
    }
}
