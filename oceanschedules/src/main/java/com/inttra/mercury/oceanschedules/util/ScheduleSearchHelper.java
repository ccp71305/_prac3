package com.inttra.mercury.oceanschedules.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.rto.LocationSearch.SearchDateType;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.Bool;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.DateRange;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.DestPortUnlocCodeTerm;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.DestinationArrivalDateRange;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.InternalScheduleSearch;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.LoadDepartureDateRange;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.LoadPortUnlocCodeTerm;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.Must;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.MustTerms;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.RangeFilterType;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.ScheduleFilter;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.ScheduleQuery;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.ServicesTerm;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.TermFilterType;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

/**
 * Helper class for resolving valid values from query params used in searching
 * for schedule data
 *
 */
@Slf4j
public class ScheduleSearchHelper {

    private static final int QUERY_FROM = 0;
    private static final int QUERY_RESULT_SIZE = 100;

    public ScheduleSearchHelper() {
    }

    public static List<String> resolveRequestedScacCodes(String scacQueryParam) {
        List<String> requestedScacCodes = null;
        if (null != scacQueryParam && !scacQueryParam.isEmpty()) {
            requestedScacCodes = Arrays.asList(scacQueryParam.split(Pattern.quote(","))).stream()
                    .filter(Objects::nonNull)
                    .filter((String scac) -> !scac.isEmpty())
                    .map((String scac) -> {
                        return scac.toUpperCase();
                    })
                    .collect(Collectors.toList());
            if (null == requestedScacCodes || requestedScacCodes.isEmpty()) {
                log.debug("No scac codes found in scac query param");
            }
        }
        return requestedScacCodes;
    }

    public static Map<String, String> resolveAllQueryParameters(MultivaluedMap<String, String> filterMap) {
        if (null != filterMap) {
            Map<String, String> queryParams = new HashMap<>();
            for (ScheduleSearchCriteria scheduleSearchCriteria : ScheduleSearchCriteria.values()) {
                if (FunctionUtils.mapContainsKey(filterMap, scheduleSearchCriteria.getAttribute())) {
                    queryParams.put(scheduleSearchCriteria.getAttribute(), filterMap.getFirst(scheduleSearchCriteria.getAttribute()));
                }
            }
            return queryParams;
        }
        return null;
    }

    public static Object buildInternalScheduleSearchPayload(List<String> carrierIds, Map<String, String> queryParams) {
        InternalScheduleSearch internalScheduleSearchRTO = new InternalScheduleSearch();
        internalScheduleSearchRTO.setFrom(QUERY_FROM);
        internalScheduleSearchRTO.setSize(QUERY_RESULT_SIZE);
        internalScheduleSearchRTO.setQuery(buildScheduleSearchQuery(carrierIds, queryParams));
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            log.debug("payload object json -> " + objectMapper.writeValueAsString(internalScheduleSearchRTO));
        } catch (JsonProcessingException ex) {
            Logger.getLogger(ScheduleSearchHelper.class.getName()).log(Level.SEVERE, null, ex);
        }
        return internalScheduleSearchRTO;
    }

    private static ScheduleQuery buildScheduleSearchQuery(List<String> carrierIds, Map<String, String> queryParams) {
        ScheduleQuery scheduleQueryRTO = new ScheduleQuery();
        scheduleQueryRTO.setBool(buildScheduleBool(carrierIds, queryParams));
        return scheduleQueryRTO;
    }

    private static Bool buildScheduleBool(List<String> carrierIds, Map<String, String> queryParams) {
        Bool boolRTO = new Bool();
        boolRTO.setMust(buildMustRTO(carrierIds));
        boolRTO.setFilter(buildFilterRTO(queryParams));
        return boolRTO;
    }

    private static List<ScheduleFilter> buildFilterRTO(Map<String, String> queryParams) {
        List<ScheduleFilter> filterList = new ArrayList<>();
        filterList.addAll(buildFilterRanges(queryParams));
        filterList.addAll(buildFilterTerms(queryParams));
        return filterList;
    }

    private static Must buildMustRTO(List<String> carrierIds) {
        Must mustRTO = new Must();
        mustRTO.setTerms(buildMustTermsRTO(carrierIds));
        return mustRTO;
    }

    private static MustTerms buildMustTermsRTO(List<String> carrierIds) {
        MustTerms mustTermsRTO = new MustTerms();
        mustTermsRTO.setCarrierIds(carrierIds);
        return mustTermsRTO;
    }

    private static List<ScheduleFilter> buildFilterRanges(Map<String, String> queryParams) {
        List<ScheduleFilter> filterRanges = new ArrayList<>();
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute())
                && FunctionUtils.mapContainsKey(queryParams, ScheduleSearchCriteria.SEARCH_DATE.getAttribute())
                && FunctionUtils.mapContainsKey(queryParams, ScheduleSearchCriteria.WEEKS_OUT.getAttribute())) {
            RangeFilterType rangeFilter = new RangeFilterType();
            String searchDateType = queryParams.get(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute());
            if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase(searchDateType)) {
                //handle departure range filter
                LoadDepartureDateRange loadDepartureDateRange = new LoadDepartureDateRange();
                DateRange dateRange = new DateRange();
                dateRange.setLte("2013-01-01 00:00:00");
                dateRange.setGte("2013-01-01 00:00:00");
                dateRange.setFormat("yyyy-MM-dd HH:mm:ss||yyyy-MM-dd HH:mm:ss");
                loadDepartureDateRange.setDateRange(dateRange);
                rangeFilter.setRange(loadDepartureDateRange);
            } else if (SearchDateType.ByArrivalDate.name().equalsIgnoreCase(searchDateType)) {
                //handle arrival range filter
                DestinationArrivalDateRange destinationArrivalDateRange = new DestinationArrivalDateRange();
                DateRange dateRange = new DateRange();
                dateRange.setLte("2013-01-01 00:00:00");
                dateRange.setGte("2013-01-01 00:00:00");
                dateRange.setFormat("yyyy-MM-dd HH:mm:ss||yyyy-MM-dd HH:mm:ss");
                destinationArrivalDateRange.setDateRange(dateRange);
                rangeFilter.setRange(destinationArrivalDateRange);
            } else if (SearchDateType.ByCutOffDate.name().equalsIgnoreCase(searchDateType)) {
                //handle CutOffDate range filter
            }
            filterRanges.add(rangeFilter);
        }
        return filterRanges;
    }

    private static List<ScheduleFilter> buildFilterTerms(Map<String, String> queryParams) {
        List<ScheduleFilter> filterTerms = new ArrayList<>();
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchCriteria.ORIGIN_PORT.getAttribute())) {
            TermFilterType loadPortUnlocCodeTermFilter = new TermFilterType();
            LoadPortUnlocCodeTerm loadPortUnlocCodeTerm = new LoadPortUnlocCodeTerm();
            loadPortUnlocCodeTerm.setLoadPortUnlocCode(queryParams.get(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute()));
            loadPortUnlocCodeTermFilter.setTerm(loadPortUnlocCodeTerm);
            filterTerms.add(loadPortUnlocCodeTermFilter);
        }
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchCriteria.DESTINATION_PORT.getAttribute())) {
            TermFilterType destPortUnlocCodeTermFilter = new TermFilterType();
            DestPortUnlocCodeTerm destPortUnlocCodeTerm = new DestPortUnlocCodeTerm();
            destPortUnlocCodeTerm.setDestinationPortUnlocCode(queryParams.get(ScheduleSearchCriteria.DESTINATION_PORT.getAttribute()));
            destPortUnlocCodeTermFilter.setTerm(destPortUnlocCodeTerm);
            filterTerms.add(destPortUnlocCodeTermFilter);
        }
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchCriteria.SERVICES.getAttribute())) {
            TermFilterType servicesTermFilter = new TermFilterType();
            ServicesTerm servicesTerm = new ServicesTerm();
            servicesTerm.setServices(Arrays.asList(queryParams.get(ScheduleSearchCriteria.SERVICES.getAttribute()).split(Pattern.quote(","))));
            servicesTermFilter.setTerm(servicesTerm);
            filterTerms.add(servicesTermFilter);
        }
        return filterTerms;
    }
}
