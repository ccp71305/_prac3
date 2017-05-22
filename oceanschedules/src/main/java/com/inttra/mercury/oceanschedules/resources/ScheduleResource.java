package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.RecentSearchService;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchCriteria;
import java.util.List;
import javax.ws.rs.GET;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.MultivaluedMap;
import javax.ws.rs.core.Response;
import javax.ws.rs.core.SecurityContext;
import javax.ws.rs.core.UriInfo;
import lombok.extern.slf4j.Slf4j;

/**
 * Schedule resources related to carrier scheduling
 *
 */
@Path("/schedule")
@Slf4j
@Singleton
public class ScheduleResource {

    private final ScheduleService scheduleService;
    private final RecentSearchService recentSearchService;

    @Inject
    public ScheduleResource(ScheduleService scheduleService, RecentSearchService recentSearchService) {
        this.scheduleService = scheduleService;
        this.recentSearchService = recentSearchService;
    }

    /**
     *
     *
     * @param uriInfo
     * @param securityContext
     * @return
     * @throws MercuryUuidException
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getSchedules(@Context UriInfo uriInfo, @Context SecurityContext securityContext) {
        MultivaluedMap<String, String> queryParameters = null;
        if (null == uriInfo) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        } else {
            queryParameters = uriInfo.getQueryParameters();
            if(null == queryParameters
                || null == queryParameters.get(ScheduleSearchCriteria.SCAC.getAttribute())
                || null == queryParameters.get(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute())
                || null == queryParameters.get(ScheduleSearchCriteria.DEST_PORT.getAttribute())
                || null == queryParameters.get(ScheduleSearchCriteria.DATE.getAttribute())
                || null == queryParameters.get(ScheduleSearchCriteria.DATE_TYPE.getAttribute())
                || null == queryParameters.get(ScheduleSearchCriteria.DURATION.getAttribute())) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
            }
        }
        log.debug("uriInfo -> {0}", queryParameters);
        List<Schedule> schedules = scheduleService.getSchedules(queryParameters);
        saveLocationSearch(schedules, queryParameters, securityContext);
        if (null != schedules) {
            return Response.status(Response.Status.OK).entity(schedules).build();
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.RESOURCE_FETCH_EXCEPTION);
        }
    }

    private void saveLocationSearch(List<Schedule> schedules, MultivaluedMap<String, String> queryParameters, SecurityContext securityContext) {
        /*
        * TODO save successful search to recent searches
        */
    }

}
