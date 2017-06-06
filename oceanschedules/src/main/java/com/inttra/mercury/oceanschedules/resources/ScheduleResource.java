package com.inttra.mercury.oceanschedules.resources;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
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
            if (null == queryParameters
                    || null == queryParameters.get(ScheduleSearchCriteria.SCACS.getAttribute())
                    || null == queryParameters.get(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute())
                    || null == queryParameters.get(ScheduleSearchCriteria.DESTINATION_PORT.getAttribute())
                    || null == queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE.getAttribute())
                    || null == queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute())
                    || null == queryParameters.get(ScheduleSearchCriteria.WEEKS_OUT.getAttribute())) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
            }
            String searchDateType = queryParameters.get(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute()).get(0);
            if (!searchDateType.equalsIgnoreCase(SearchDateType.ByDepartureDate.name())
                    && !searchDateType.equalsIgnoreCase(SearchDateType.ByArrivalDate.name())) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_TYPE);
            }
        }
        log.debug("uriInfo -> {0}", queryParameters.toString());
        List<Schedule> schedules = scheduleService.getSchedules(queryParameters);
        try {
            saveLocationSearch(queryParameters, securityContext);
        } catch (Exception e) {
            log.error("Couldn't save search query.");
        }
        if (null != schedules) {
            String scheduleListJson = buildScheduleListJson();
            ObjectMapper objectMapper = new ObjectMapper();
            JavaType type = objectMapper.getTypeFactory().constructCollectionType(List.class, Map.class);
            try {
                List<Map> obj = objectMapper.readValue(scheduleListJson, type);
                return Response.status(Response.Status.OK).entity(obj).build();
            } catch (IOException ex) {
                log.error("Encountered IOException -> ", ex);
                throw new MercuryUuidException(0, "JSONParseException");
            }
            //return Response.status(Response.Status.OK).entity(schedules).build();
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
        List<String> services = new ArrayList<>();
        if (FunctionUtils.mapContainsKey(queryParameters, ScheduleSearchCriteria.SERVICES.getAttribute())) {
            List<String> servicesQueryParam = queryParameters.get(ScheduleSearchCriteria.SERVICES.getAttribute());
            if (!servicesQueryParam.isEmpty()) {
                services.addAll(servicesQueryParam);
            }
        }

        List<String> nearByPortOrigin = queryParameters.get(ScheduleSearchCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute());
        boolean includeNearByOriginPort = false;
        if(!nearByPortOrigin.isEmpty()) {
            includeNearByOriginPort = Boolean.valueOf(nearByPortOrigin.get(0));
        }

        List<String> nearByPortDestination = queryParameters.get(ScheduleSearchCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute());
        boolean includeNearByDestinationPort = false;
        if(!nearByPortDestination.isEmpty()) {
            includeNearByDestinationPort = Boolean.valueOf(nearByPortDestination.get(0));
        }

        List<String> scacs = Arrays.asList(String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.SCACS.getAttribute())).split(","));

        try {

            LocationSearch locationSearch = LocationSearch.builder()
                    .scacs(scacs)
                    .originPort(String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute())))
                    .destinationPort(String.join(Pattern.quote(","), queryParameters.get(ScheduleSearchCriteria.DESTINATION_PORT.getAttribute())))
                    .searchDateType(matchedSearchDateType)
                    .weeksOut(Integer.parseInt(durationParam))
                    .services(services)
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

    private String buildScheduleListJson() {
        String scheduleListJson = "[{"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2015\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Minnow\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"30-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"19-Nov-2016\","
                + "	\"totalDuration\": 22,"
                + "	\"legs\": [{"
                + "		\"sequence\": 1,"
                + "		\"transportType\": \"Ocean Vessel\","
                + "		\"transportName\": \"Transport 1\","
                + "		\"conveyanceNumber\": \"OBI1\","
                + "		\"transportID\": \"Transport ID1\","
                + "		\"serviceName\": \"NEUATL2\","
                + "		\"departureUnloc\": \"NYC\","
                + "		\"departureCityName\": \"New York\","
                + "		\"departureCountry\": \"United States\","
                + "		\"departureSubdivision\": \"\","
                + "		\"departureTerminal\": \"APM Terminal\","
                + "		\"departureDate\": \"30-Oct-2016\","
                + "		\"arrivalUnloc\": \"EWR\","
                + "		\"arrivalCityName\": \"Newark\","
                + "		\"arrivalCountry\": \"United States\","
                + "		\"arrivalSubdivision\": \"\","
                + "		\"arrivalTerminal\": \"MSC Terminal Valencia\","
                + "		\"arrivalDate\": \"8-Nov-2016\","
                + "		\"transitDuration\": 11,"
                + "		\"transshipmentIndicator\": \"Y\""
                + "	},  {"
                + "		\"sequence\": 2,"
                + "		\"transportType\": \"Ocean Vessel\","
                + "		\"transportName\": \"Transport 2\","
                + "		\"conveyanceNumber\": \"OBI2\","
                + "		\"transportID\": \"Transport ID2\","
                + "		\"serviceName\": \"NEUATL2\","
                + "		\"departureUnloc\": \"EWR\","
                + "		\"departureCityName\": \"Newark\","
                + "		\"departureCountry\": \"United States\","
                + "		\"departureSubdivision\": \"\","
                + "		\"departureTerminal\": \"APM Terminal\","
                + "		\"departureDate\": \"8-Nov-2016\","
                + "		\"arrivalUnloc\": \"VAL\","
                + "		\"arrivalCityName\": \"Valencia\","
                + "		\"arrivalCountry\": \"Spain\","
                + "		\"arrivalSubdivision\": \"\","
                + "		\"arrivalTerminal\": \"MSC Terminal Valencia\","
                + "		\"arrivalDate\": \"19-Nov-2016\","
                + "		\"transitDuration\": 11,"
                + "		\"transshipmentIndicator\": \"Y\""
                + "	}]"
                + "},  {"
                + "	\"carrierName\": \"Hapag-Lloyd\","
                + "	\"scac\": \"HLCU\","
                + "	\"terminalCutoff\": \"29-Oct-2016\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Caine\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"30-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"19-Nov-2016\","
                + "	\"totalDuration\": 3"
                + "},  {"
                + "	\"carrierName\": \"Maersk line\","
                + "	\"scac\": \"MAEU\","
                + "	\"terminalCutoff\": \"29-Oct-2017\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"30-Oct-2017\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"19-Nov-2017\","
                + "	\"totalDuration\": 13"
                + "},  {"
                + "	\"carrierName\": \"MSC\","
                + "	\"scac\": \"MSCU\","
                + "	\"terminalCutoff\": \"29-Oct-2018\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"30-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"19-Nov-2016\","
                + "	\"totalDuration\": 15"
                + "},  {"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2019\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"Nework Terminal\","
                + "	\"originDepartureDate\": \"30-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"19-Nov-2016\","
                + "	\"totalDuration\": 54"
                + "},  {"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2015\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"30-Oct-2015\","
                + "	\"destinationUnloc\": \"Antartica\","
                + "	\"destinationCityName\": \"Antartica\","
                + "	\"destinationCountry\": \"\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Antartic Terminal\","
                + "	\"destinationArrivalDate\": \"19-Nov-2015\","
                + "	\"totalDuration\": 8"
                + "},  {"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2021\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"25-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"14-Nov-2016\","
                + "	\"totalDuration\": 6"
                + "},  {"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2022\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"26-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"originSubdivision\": \"\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"15-Nov-2016\","
                + "	\"totalDuration\": 21"
                + "},  {"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2023\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originSubdivision\": \"\","
                + "	\"originCountry\": \"United States\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"27-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"16-Nov-2016\","
                + "	\"totalDuration\": 19"
                + "},  {"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2024\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"28-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"17-Nov-2016\","
                + "	\"totalDuration\": 19"
                + "},  {"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2025\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"29-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"originSubdivision\": \"\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"18-Nov-2016\","
                + "	\"totalDuration\": 19"
                + "},  {"
                + "	\"carrierName\": \"Hamburg Sud\","
                + "	\"scac\": \"SUDU\","
                + "	\"terminalCutoff\": \"29-Oct-2026\","
                + "	\"bkCutoff\": null,"
                + "	\"siCutoff\": null,"
                + "	\"hazBkCutoff\": null,"
                + "	\"vgmCutoff\": null,"
                + "	\"reeferCutoff\": null,"
                + "	\"serviceName\": \"NEUATL2\","
                + "	\"vesselName\": \"MSC Bremen\","
                + "	\"voyageNumber\": \"035E\","
                + "	\"imoNumber\": null,"
                + "	\"originUnloc\": \"NYC\","
                + "	\"originCityName\": \"New York\","
                + "	\"originCountry\": \"United States\","
                + "	\"originSubdivision\": \"\","
                + "	\"originTerminal\": \"APM Terminal\","
                + "	\"originDepartureDate\": \"30-Oct-2016\","
                + "	\"destinationUnloc\": \"VAL\","
                + "	\"destinationCityName\": \"Valencia\","
                + "	\"destinationCountry\": \"Spain\","
                + "	\"destinationSubdivision\": \"\","
                + "	\"destinationTerminal\": \"MSC Terminal Valencia\","
                + "	\"destinationArrivalDate\": \"19-Nov-2016\","
                + "	\"totalDuration\": 19"
                + "}]";
        return scheduleListJson;
    }

}
