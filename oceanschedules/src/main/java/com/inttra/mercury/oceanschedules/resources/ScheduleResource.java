package com.inttra.mercury.oceanschedules.resources;

import com.google.inject.Inject;
import com.inttra.mercury.authentication.User;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.exception.MercuryUuidException;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.rto.LocationSearch.SearchDateType;
import com.inttra.mercury.oceanschedules.rto.Schedule;
import com.inttra.mercury.oceanschedules.service.RecentSearchService;
import com.inttra.mercury.oceanschedules.service.ScheduleService;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchCriteria;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.io.IOException;
import java.util.*;
import java.util.regex.Pattern;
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
            checkScheduleSearchRequiredQueryParams(queryParameters);
            String searchDateType = queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute()).get(0);
            if (!searchDateType.equalsIgnoreCase(SearchDateType.ByDepartureDate.name())
                    && !searchDateType.equalsIgnoreCase(SearchDateType.ByArrivalDate.name())) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_TYPE);
            }
        }
        log.debug("uriInfo -> {0}", queryParameters.toString());
        List<Schedule> schedules = scheduleService.getSchedules(queryParameters);
        saveLocationSearch(queryParameters, securityContext);
        if (null != schedules) {
            return Response.status(Response.Status.OK).entity(schedules).build();
        } else {
            return Response.status(Response.Status.OK).entity(Collections.EMPTY_LIST).build();
        }
    }

    private void saveLocationSearch(MultivaluedMap<String, String> queryParameters, SecurityContext securityContext) {
        String dateType = String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute()));
        LocationSearch.SearchDateType matchedSearchDateType = LocationSearch.SearchDateType.ByArrivalDate;
        for (LocationSearch.SearchDateType searchDateType : SearchDateType.values()) {
            if (searchDateType.toString().equalsIgnoreCase(dateType)) {
                matchedSearchDateType = searchDateType;
            }
        }
        String durationParam = String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.WEEKS_OUT.getAttribute()));
        String directOnly = null;
        if (FunctionUtils.mapContainsKey(queryParameters, ScheduleSearchCriteria.DIRECT_ONLY.getAttribute())) {
            directOnly = String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.DIRECT_ONLY.getAttribute()));
        }

        List<String> nearByPortOrigin = queryParameters.get(ScheduleSearchCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute());
        boolean includeNearByOriginPort = false;
        if(nearByPortOrigin != null && !nearByPortOrigin.isEmpty()) {
            includeNearByOriginPort = Boolean.valueOf(nearByPortOrigin.get(0));
        }

        List<String> nearByPortDestination = queryParameters.get(ScheduleSearchCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute());
        boolean includeNearByDestinationPort = false;
        if(nearByPortDestination != null && !nearByPortDestination.isEmpty()) {
            includeNearByDestinationPort = Boolean.valueOf(nearByPortDestination.get(0));
        }

        List<String> scacs = Arrays.asList(String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.SCACS.getAttribute())).split(","));

        try {

            LocationSearch locationSearch = LocationSearch.builder()
                    .scacs(scacs)
                    .originPort(String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute())).toUpperCase())
                    .destinationPort(String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.DESTINATION_PORT.getAttribute())).toUpperCase())
                    .searchDateType(matchedSearchDateType)
                    .weeksOut(Integer.parseInt(durationParam))
                    .services(Collections.emptyList())
                    .updateTimestamp(new Date())
                    .directOnly(Boolean.valueOf(String.join(Pattern.quote(","), directOnly)))
                    .includeNearbyOriginPorts(includeNearByOriginPort)
                    .includeNearbyDestinationPorts(includeNearByDestinationPort)
                    .build();
            recentSearchService.saveRecentLocationSearch(locationSearch, ((User) securityContext.getUserPrincipal()).getUserId());
        } catch (NumberFormatException | IOException ex) {
            log.error("SaveLocationSearch error -> ", ex);
        }
    }
    
    private void checkScheduleSearchRequiredQueryParams(MultivaluedMap<String, String> queryParameters) {
        if (null == queryParameters
                || null == queryParameters.get(ScheduleSearchCriteria.SCACS.getAttribute())
                || queryParameters.get(ScheduleSearchCriteria.SCACS.getAttribute()).isEmpty()
                || null == queryParameters.get(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute())
                || queryParameters.get(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute()).isEmpty()
                || null == queryParameters.get(ScheduleSearchCriteria.DESTINATION_PORT.getAttribute())
                || queryParameters.get(ScheduleSearchCriteria.DESTINATION_PORT.getAttribute()).isEmpty()
                || null == queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE.getAttribute())
                || queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE.getAttribute()).isEmpty()
                || null == queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute())
                || queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute()).isEmpty()
                || null == queryParameters.get(ScheduleSearchCriteria.WEEKS_OUT.getAttribute())
                || queryParameters.get(ScheduleSearchCriteria.WEEKS_OUT.getAttribute()).isEmpty()) {
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
        }
    }
}
