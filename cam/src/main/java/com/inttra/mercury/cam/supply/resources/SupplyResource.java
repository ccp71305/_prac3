package com.inttra.mercury.cam.supply.resources;

import com.codahale.metrics.annotation.Timed;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.YearAndWeek;
import com.inttra.mercury.cam.supply.service.SupplyService;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.Supply;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.validator.constraints.NotBlank;

import javax.inject.Inject;
import javax.validation.Valid;
import javax.validation.constraints.Pattern;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.WebApplicationException;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Path("/supply")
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
    public Map<Integer, List<Supply>> getSupplies(@Context SecurityContext securityContext,
                                                  @Pattern(regexp = YearAndWeek.REGEXP) @NotBlank @QueryParam("from") String from,
                                                  @Pattern(regexp = YearAndWeek.REGEXP) @NotBlank @QueryParam("to") String to) throws NetworkParticipantNotFoundException {
        final YearAndWeek rangeStart = YearAndWeek.of(from);
        final YearAndWeek rangeEnd = YearAndWeek.of(to);
        if (rangeStart.toInt() > rangeEnd.toInt()) {
            throw new WebApplicationException("Range bounds are invalid, from is greater then to.", Response.Status.BAD_REQUEST);
        }
        final User user = (User) securityContext.getUserPrincipal();
        try {
            List<Supply> supplies = supplyService.find(user.getCompanyId(), rangeStart, rangeEnd);
            return supplies.stream().collect(Collectors.groupingBy(Supply::getYearAndWeek));
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }

    @POST
    @Timed
    @Path("/save")
    public Optional<List<Supply>> saveSupplies(@Context SecurityContext securityContext, @Valid MultiSupply multiSupply) throws NetworkParticipantNotFoundException {
        final User user = (User) securityContext.getUserPrincipal();
        try {
            return supplyService.save(user.getCompanyId(), multiSupply.toSupplies());
        } catch (NetworkParticipantNotFoundException e) {
            throw new WebApplicationException(e, Response.Status.BAD_REQUEST);
        }
    }
}
