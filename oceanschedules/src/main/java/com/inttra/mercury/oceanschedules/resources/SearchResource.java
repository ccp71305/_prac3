package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.model.InttraSchedule;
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
import java.util.List;

/**
 * Schedule resources related to carrier scheduling
 *
 * @swaggerNotes 'implicitParam' notation - name|dataType|paramType|required|defaultValue|minValue|maxValue|allowableValues|allowMultiple|description
 * 'responseMessage' notation - statusCode message `object
 */
@Slf4j
@Path("/search")
public class SearchResource {

    private final ScheduleService scheduleService;

    @Inject
    public SearchResource(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    @GET
    @RolesAllowed({"OCEANSCHEDULE_API_USER", "OCEANSCHEDULE_USER"})
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response search(@Context UriInfo uriInfo, @Context SecurityContext securityContext) {
        MultivaluedMap<String, String> queryParameters = null;
        if (uriInfo != null) {
            queryParameters = uriInfo.getQueryParameters();
            List<InttraSchedule> schedules = scheduleService.getSchedulesNewProcess(queryParameters);
            log.info("Returning {} schedules", schedules.size());
            return Response.status(Response.Status.OK).entity(schedules).build();
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }
}
