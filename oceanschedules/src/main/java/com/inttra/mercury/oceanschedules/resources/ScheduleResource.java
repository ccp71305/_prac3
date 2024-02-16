package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
import com.inttra.mercury.oceanschedules.service.ScheduleSearchService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiResponse;
import io.swagger.annotations.ApiResponses;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.jetty.http.HttpStatus;

import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import jakarta.ws.rs.core.UriInfo;
import java.time.Duration;
import java.time.Instant;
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

    private final ScheduleSearchService scheduleService;

    @Inject
    public ScheduleResource(ScheduleSearchService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /**
     * Search for carrier schedules
     *
     * @param uriInfo HTTP URI details
     * @param securityContext Identity and security info of the entity invoking request
     * @throws MercuryUuidException On failures, throws common Mercury Exception
     */
    @GET
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER", "NETWORK_ADMIN"})
    @Timed
    @ApiOperation(value = "Search for port-pairs", response = InttraSchedule.class, responseContainer = "List")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "Authorization", value = "Bearer <your-token-here>", required = true, dataType = "string", paramType = "header"),
            @ApiImplicitParam(name = "originPort", value = "UNECE Location Code of Origin Port", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "destinationPort", value = "UNECE Location Code of Destination Port", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "searchDate", value = "Local Departure Date or Arrival Date, [YYYY-MM-DD] format", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "searchDateType", value = "Type of date", allowableValues = "ByDepartureDate, ByArrivalDate", required = true, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "weeksOut", value = "Number of weeks", allowableValues = "range[1, 6]", required = true, dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "scacs", value = "Comma separated list of scac codes. If scac code(s) are not provided, defaults to all available scac codes", required = false, dataType = "string", paramType = "query"),
            @ApiImplicitParam(name = "directOnly", value = "Search for direct schedules only", required = false, dataType = "boolean", paramType = "query", defaultValue = "false"),
            @ApiImplicitParam(name = "includeNearbyOriginPorts", value = "Include surrounding ports for Origin port", required = false, dataType = "boolean", paramType = "query", defaultValue = "false"),
            @ApiImplicitParam(name = "includeNearbyDestinationPorts", value = "Include surrounding ports for Destination port", required = false, dataType = "boolean", paramType = "query", defaultValue = "false")
    })
    @ApiResponses(value = {
            @ApiResponse(code = 200, message = "200 Successful response returning a list of schedules"),
            @ApiResponse(code = 400, message = "Invalid parameters passed"),
            @ApiResponse(code = 401, message = "User is unauthorized "),
            @ApiResponse(code = 403, message = "User is forbidden"),
            @ApiResponse(code = 500, message = "An error has occurred")
    })
    public Response getSchedules(@Context UriInfo uriInfo, @Context SecurityContext securityContext) {
        if (null == uriInfo) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
        Instant startTime = Instant.now();
        List<InttraSchedule> schedules = null;
        int status = HttpStatus.OK_200;
        try {
            MultivaluedMap<String, String> queryParameters = uriInfo.getQueryParameters();
            log.debug("uriInfo -> {}", queryParameters);
            schedules = scheduleService.getSchedules(queryParameters);
            return Response.status(status).entity(schedules).build();
        } catch (MercuryUuidException e) {
            status = e.getErrorCode();
            throw e;
        } catch (Exception e) {
            log.error("Unknown Exception Occurred: ", e);
            status = HttpStatus.INTERNAL_SERVER_ERROR_500;
            throw new MercuryUuidException(500, "INTERNAL SERVER ERROR");
        } finally {
            long elapsedMills = Duration.between(startTime, Instant.now()).toMillis();
            log.info("Completed request to {} in {} ms, returning status code {}, with {} schedules", uriInfo.getRequestUri(), elapsedMills, status, schedules==null?0:schedules.size() );
        }
    }

}
