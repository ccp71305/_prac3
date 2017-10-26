package com.inttra.mercury.cam.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.RateType;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidYearAndWeek;
import com.inttra.mercury.cam.core.validation.ValidationException;
import com.inttra.mercury.cam.supply.model.MatchedSupply;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.service.SupplyService;
import lombok.extern.slf4j.Slf4j;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.ws.rs.Consumes;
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

@Path("/supplies")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class SupplyResource {
    private final SupplyService supplyService;

    @Inject
    public SupplyResource(SupplyService supplyService) {
        this.supplyService = supplyService;
    }

    @GET
    @Timed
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

    @GET
    @Path("/search")
    @Timed
    public List<Supply> search(@Context SecurityContext securityContext,
                               @QueryParam("yeak") int year,
                               @QueryParam("week") int week,
                               @QueryParam("portOfLoad") String portOfLoad,
                               @QueryParam("rateType") RateType rateType,
                               @QueryParam("carrierParticipantId") String carrierParticipantId,
                               @QueryParam("contractId") String contractId,
                               @QueryParam("serviceId") String serviceId) {
        final User user = (User) securityContext.getUserPrincipal();
        return null;
    }

    @GET
    @Path("/bestMatch")
    @Timed
    public MatchedSupply search(@Context SecurityContext securityContext,
                                @QueryParam("forecastUniqueId") String forecastUniqueId) {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.getForecastByIdAndFindMatchedSupplies(user.getCompanyId(), forecastUniqueId);
        } catch (NetworkParticipantNotFoundException ex) {
            throw new WebApplicationException(ex.getMessage(), Response.Status.BAD_REQUEST);
        }
    }
}
