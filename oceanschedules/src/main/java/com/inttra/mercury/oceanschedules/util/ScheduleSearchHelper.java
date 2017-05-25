package com.inttra.mercury.oceanschedules.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.Bool;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.DestPortUnlocCodeTerm;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.InternalScheduleSearch;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.LoadDepartureDate;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.LoadDepartureDateRange;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.LoadPortUnlocCodeTerm;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.Must;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.MustTerms;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.RangeFilterType;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.ScheduleFilter;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.ScheduleQuery;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.TermFilterType;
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
import java.util.stream.Stream;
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
            queryParams.put(ScheduleSearchCriteria.SCACS.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.SCACS.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.ORIGIN_PORT.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.DESTINATION_PORT.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.DESTINATION_PORT.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.SEARCH_DATE.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.SEARCH_DATE.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.SEARCH_DATE_TYPE.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.WEEKS_OUT.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.WEEKS_OUT.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.SERVICES.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.SERVICES.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.VESSEL_NAME.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.VESSEL_NAME.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.DIRECT_ONLY.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.DIRECT_ONLY.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute()));
            queryParams.put(ScheduleSearchCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute(), filterMap.getFirst(ScheduleSearchCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute()));
            return queryParams;
        }
        return null;
    }

    public static Object buildInternalScheduleSearchPayload(List<String> companyNames, Map<String, String> queryParams) {
        InternalScheduleSearch internalScheduleSearchRTO = new InternalScheduleSearch();
        internalScheduleSearchRTO.setFrom(QUERY_FROM);
        internalScheduleSearchRTO.setSize(QUERY_RESULT_SIZE);
        internalScheduleSearchRTO.setQuery(buildScheduleSearchQuery());
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            log.debug("payload object json -> " + objectMapper.writeValueAsString(internalScheduleSearchRTO));
        } catch (JsonProcessingException ex) {
            Logger.getLogger(ScheduleSearchHelper.class.getName()).log(Level.SEVERE, null, ex);
        }
        return internalScheduleSearchRTO;
    }

    private static ScheduleQuery buildScheduleSearchQuery() {
        ScheduleQuery scheduleQueryRTO = new ScheduleQuery();
        scheduleQueryRTO.setBool(buildScheduleBool());
        return scheduleQueryRTO;
    }

    private static Bool buildScheduleBool() {
        Bool boolRTO = new Bool();
        boolRTO.setMust(buildMustRTO());
        boolRTO.setFilter(buildFilterRTO());
        return boolRTO;
    }

    private static List<ScheduleFilter> buildFilterRTO() {
        List<ScheduleFilter> filterList = new ArrayList<>();
        filterList.addAll(buildFilterRanges());
        filterList.addAll(buildFilterTerms());
        return filterList;
    }

    private static Must buildMustRTO() {
        Must mustRTO = new Must();
        mustRTO.setTerms(buildMustTermsRTO());
        return mustRTO;
    }

    private static MustTerms buildMustTermsRTO() {
        MustTerms mustTermsRTO = new MustTerms();
        List<String> companyNames = new ArrayList<>();
        companyNames.add("K LINE");
        companyNames.add("MAERSK LINE");
        companyNames.add("HAMBURG SÜD");
        mustTermsRTO.setCompanyName(companyNames);
        return mustTermsRTO;
    }

    private static List<ScheduleFilter> buildFilterRanges() {
        List<ScheduleFilter> filterRanges = new ArrayList<>();
        RangeFilterType rangeFilter = new RangeFilterType();
        LoadDepartureDateRange loadDepartureDateRange = new LoadDepartureDateRange();
        LoadDepartureDate loadDepartureDate = new LoadDepartureDate();
        loadDepartureDate.setGte("2013-01-01 00:00:00");
        loadDepartureDate.setFormat("yyyy-MM-dd HH:mm:ss||yyyy-MM-dd HH:mm:ss");
        loadDepartureDateRange.setLoadDepartureDate(loadDepartureDate);
        rangeFilter.setRange(loadDepartureDateRange);
        filterRanges.add(rangeFilter);
        return filterRanges;
    }

    private static List<ScheduleFilter> buildFilterTerms() {
        List<ScheduleFilter> filterTerms = new ArrayList<>();
        TermFilterType loadPortUnlocCodeTermFilter = new TermFilterType();
        LoadPortUnlocCodeTerm loadPortUnlocCodeTerm = new LoadPortUnlocCodeTerm();
        loadPortUnlocCodeTerm.setLoadPortUnlocCode("BRPNG");
        loadPortUnlocCodeTermFilter.setTerm(loadPortUnlocCodeTerm);
        filterTerms.add(loadPortUnlocCodeTermFilter);

        TermFilterType destPortUnlocCodeTermFilter = new TermFilterType();
        DestPortUnlocCodeTerm destPortUnlocCodeTerm = new DestPortUnlocCodeTerm();
        destPortUnlocCodeTerm.setDestinationPortUnlocCode("KRPUS");
        destPortUnlocCodeTermFilter.setTerm(destPortUnlocCodeTerm);
        filterTerms.add(destPortUnlocCodeTermFilter);
        return filterTerms;
    }
}
