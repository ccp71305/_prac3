package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.core.UriInfo;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;

/**
 * Schedule search resource
 */
@Path("/schedule")
@Slf4j
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Api(value = "Schedule Search API")
public class ScheduleResource {

    private final ScheduleService scheduleService;

    @Inject
    public ScheduleResource(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /**
     * Search for carrier schedules
     *
     * @param uriInfo
     * @param securityContext
     * @throws MercuryUuidException
     */
    @GET
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @ApiOperation(value = "Search for port-pairs", response = InttraSchedule.class, responseContainer = "List")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "originPort", value = "UNECE Location Code of Origin Port", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "destinationPort", value = "UNECE Location Code of Destination Port", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "searchDate", value = "Departure Date or Arrival Date", required = true, dataType = "LocalDate", paramType = "query"),
            @ApiImplicitParam(name = "searchDateType", value = "Type of date: ByDepartureDate, ByArrivalDate", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "weeksOut", value = "Number of weeks (1 to 6)", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "scacs", value = "Comma sepaarated list of scac codes, or empty for all scac codes", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "directOnly", value = "Search for direct schedules only", required = false, dataType = "boolean", paramType = "query"),
            @ApiImplicitParam(name = "includeNearbyOriginPorts", value = "Include surrounding ports for Origin port", required = false, dataType = "boolean", paramType = "query"),
            @ApiImplicitParam(name = "includeNearbyDestinationPorts", value = "Include surrounding ports for Destination port", required = false, dataType = "boolean", paramType = "query")
    })
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "200 Successful response returning a list of schedules"),
            @ApiResponse(code = 400, message = "Invalid parameters passed"),
            @ApiResponse(code = 401, message = "User is unauthorized "),
            @ApiResponse(code = 403, message = "User is forbidden"),
            @ApiResponse(code = 500, message = "An error has occurred")
    })
    public Response getSchedules(@Context UriInfo uriInfo, @Context SecurityContext securityContext) {
        Instant startTime = Instant.now();
        MultivaluedMap<String, String> queryParameters = null;
        if (null == uriInfo) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        } else {
            queryParameters = uriInfo.getQueryParameters();
            log.debug("uriInfo -> {0}", queryParameters.toString());
        }
        List<Schedule> schedules = scheduleService.getSchedules(queryParameters);
        Instant endTime = Instant.now();
        double duration = Duration.between(startTime,endTime).toMillis() / 1.0;
        if (schedules == null) {
            schedules = Collections.emptyList();
        }
        log.info(String.format("Duration: %s ms", duration));
        return Response.status(Response.Status.OK).entity(schedules).build();
    }

}
