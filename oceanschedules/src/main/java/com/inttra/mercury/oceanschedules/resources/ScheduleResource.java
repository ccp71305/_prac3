package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import lombok.extern.slf4j.Slf4j;

import javax.annotation.security.RolesAllowed;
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
 * Schedule resources related to carrier scheduling
 *
 * @swaggerNotes 'implicitParam' notation - name|dataType|paramType|required|defaultValue|minValue|maxValue|allowableValues|allowMultiple|description
 * 'responseMessage' notation - statusCode message `object
 */
@Path("/schedule")
@Slf4j
public class ScheduleResource {

    private final ScheduleService scheduleService;

    @Inject
    public ScheduleResource(ScheduleService scheduleService) {
        log.info("Started ScheduleResource");
        this.scheduleService = scheduleService;
    }

    /**
     * Search for carrier schedules
     *
     * @param uriInfo
     * @param securityContext
     * @throws MercuryUuidException
     * @authorization required
     * @scope OCEANSCHEDULE_USER
     * @scope OCEANSCHEDULE_API_USER
     * @implicitParam scac|String|query|true|||||true|carrier SCAC code
     * @implicitParam searchDate|String|query|true|||||false|search date in format yyyy-MM-dd
     * @implicitParam searchDateType|String|query|true||||byArrivalDate,byDepartureDate|false|Search date type which can be 'byArrivalDate' or 'byDepartureDate'
     * @implicitParam originPort|String|query|true|||||false|origin port UN location code
     * @implicitParam destinationPort|String|query|true|||||false|destination port UN location code
     * @implicitParam weeksOut|Integer|query|true||1|6|1,2,3,4,5,6|false|number of weeks to include in the search. Can be a single digit between 1 and 6
     * @implicitParam includeNearbyOriginPorts|boolean|query|false||||true,false|false|includes nearby ports to the submitted originPort
     * @implicitParam includeNearbyDestinationPorts|boolean|query|false||||true,false|false|includes nearby ports to the submitted destinationPort
     * @responseMessage 200 Successful response returning a list of schedules
     * @responseType java.util.List<com.inttra.mercury.oceanschedules.rto.Schedule>
     * @responseMessage 400 Invalid parameters passed `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 401 User is unauthorized `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 403 User is forbidden `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     * @responseMessage 500 An error has occurred `com.inttra.mercury.oceanschedules.exception.OSExceptionResponse
     */
    @GET
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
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
            schedules = Collections.EMPTY_LIST;
        }
        log.info(String.format("Duration: %s ms", duration));
        return Response.status(Response.Status.OK).entity(schedules).build();
    }

}
