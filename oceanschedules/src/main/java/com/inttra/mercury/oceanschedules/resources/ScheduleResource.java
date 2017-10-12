package com.inttra.mercury.oceanschedules.resources;

import com.codahale.metrics.annotation.Timed;
import com.google.inject.Inject;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import java.util.Collections;
import java.util.List;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.*;
import lombok.extern.slf4j.Slf4j;

/**
 * Schedule resources related to carrier scheduling
 *
 */
@Path("/schedule")
@Slf4j
public class ScheduleResource {

    private final ScheduleService scheduleService;

    @Inject
    public ScheduleResource(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    /**
     *
     *
     * @param uriInfo
     * @param securityContext
     * @throws MercuryUuidException
     * @authentication Required
     * @responseType com.inttra.mercury.oceanschedules.rto.Schedule
     * @implicitParam scac|String|query|true|||||true|carrier SCAC code
     *
     */
    @GET
    @Timed
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSchedules(@Context UriInfo uriInfo, @Context SecurityContext securityContext) {
        MultivaluedMap<String, String> queryParameters = null;
        if (null == uriInfo) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        } else {
            queryParameters = uriInfo.getQueryParameters();
            log.debug("uriInfo -> {0}", queryParameters.toString());
        }
        List<Schedule> schedules = scheduleService.getSchedules(queryParameters);
        if (null != schedules) {
            return Response.status(Response.Status.OK).entity(schedules).build();
        } else {
            return Response.status(Response.Status.OK).entity(Collections.EMPTY_LIST).build();
        }
    }

}
