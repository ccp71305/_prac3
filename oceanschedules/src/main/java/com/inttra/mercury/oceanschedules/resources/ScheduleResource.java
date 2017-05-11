package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.rto.ScheduleRTO;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import java.util.List;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.UriInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * Schedule resources related to carrier scheduling
 *
 */
@Path(value = "/oceanschedules/schedule")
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
     * @return
     * @throws MercuryUuidException
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSchedules(@Context UriInfo uriInfo) throws MercuryUuidException {
        MultivaluedMap<String, String> queryParameters = null;
        if (null != uriInfo) {
            queryParameters = uriInfo.getQueryParameters();
        }
        log.debug("uriInfo -> {0}", queryParameters);
        List<ScheduleRTO> schedules = scheduleService.getSchedules(queryParameters);
        if (null != schedules) {
            return Response.status(Response.Status.OK).entity(schedules).build();
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }
}
