package com.inttra.mercury.oceanschedules.util;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.InternalScheduleSearch;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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
            resolveRequiredQueryParams(filterMap, queryParams);
            resolveOptionalQueryParams(filterMap, queryParams);
            return queryParams;
        }
        return null;
    }

    private static void resolveOptionalQueryParams(MultivaluedMap<String, String> filterMap, Map<String, String> queryParams) {
        for (ScheduleSearchOptionalCriteria scheduleSearchOptionalCriteria : ScheduleSearchOptionalCriteria.values()) {
            if (FunctionUtils.mapContainsKey(filterMap, scheduleSearchOptionalCriteria.getAttribute())) {
                String optionalParam = filterMap.getFirst(scheduleSearchOptionalCriteria.getAttribute());
                if (null != optionalParam && !optionalParam.isEmpty()) {
                    queryParams.put(scheduleSearchOptionalCriteria.getAttribute(), optionalParam);
                }
            }
        }
        enforceNearbyOriginPortsParamValue(queryParams);
        enforceNearbyDestinationPortsParamValue(queryParams);
    }

    private static void resolveRequiredQueryParams(MultivaluedMap<String, String> filterMap, Map<String, String> queryParams) throws MercuryOSRequestException {
        for (ScheduleSearchRequiredCriteria scheduleSearchRequiredCriteria : ScheduleSearchRequiredCriteria.values()) {
            if (FunctionUtils.mapContainsKey(filterMap, scheduleSearchRequiredCriteria.getAttribute())
                    && !Strings.isNullOrEmpty(filterMap.getFirst(scheduleSearchRequiredCriteria.getAttribute()))) {
                queryParams.put(scheduleSearchRequiredCriteria.getAttribute(), filterMap.getFirst(scheduleSearchRequiredCriteria.getAttribute()));
            } else {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
            }
        }
        enforceSearchByTypeParamValue(queryParams);
        enforceSearchDateFormat(queryParams);
    }

    public static boolean isIncludingNearbyOriginPorts(Map<String, String> queryParams) {
        String includeNearbyOriginPortsParam = ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute();
        if (FunctionUtils.mapContainsKey(queryParams, includeNearbyOriginPortsParam)) {
            return Boolean.parseBoolean(queryParams.get(includeNearbyOriginPortsParam));
        } else {
            return false;
        }
    }

    public static boolean isIncludingNearbyDestinationPorts(Map<String, String> queryParams) {
        String includeNearbyDestinationPortsParam = ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute();
        if (FunctionUtils.mapContainsKey(queryParams, includeNearbyDestinationPortsParam)) {
            return Boolean.parseBoolean(queryParams.get(includeNearbyDestinationPortsParam));
        } else {
            return false;
        }
    }

    public static Object buildInternalScheduleSearchPayload(Set<String> carrierIds, Map<String, String> queryParams, int maxQueryResultSize) {
        InternalScheduleSearch internalScheduleSearchRTO = InttraScheduleQueryBuilder.buildInternalScheduleSearchQuery(carrierIds, queryParams, maxQueryResultSize);
        return internalScheduleSearchRTO;
    }

    private static void enforceSearchByTypeParamValue(Map<String, String> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute())) {
            String searchDateType = queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute());
            if (!searchDateType.equalsIgnoreCase(SearchDateType.ByDepartureDate.name())
                    && !searchDateType.equalsIgnoreCase(SearchDateType.ByArrivalDate.name())) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_TYPE);
            }
        }
    }

    private static void enforceSearchDateFormat(Map<String, String> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute())
                && null != queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute())) {
            String searchDate = queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute());
            try {
                SimpleDateFormat scheduleQueryParamDateFormat = new SimpleDateFormat(TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute());
                scheduleQueryParamDateFormat.setLenient(false);
                Date date = scheduleQueryParamDateFormat.parse(searchDate);
                if (searchDate.equals(scheduleQueryParamDateFormat.format(date))) {
                    return;
                }
            } catch (ParseException pe) {
                log.error("Encountered ParseException parsing string " + searchDate, pe);
            }
            throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_FORMAT);

        }
    }

    private static void enforceNearbyOriginPortsParamValue(Map<String, String> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute())) {
            String includeNearbyOriginPorts = queryParams.get(ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute());
            if (!Boolean.TRUE.toString().equalsIgnoreCase(includeNearbyOriginPorts)
                    && !Boolean.FALSE.toString().equalsIgnoreCase(includeNearbyOriginPorts)) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_ORIGIN_PORTS_PARAM_FORMAT);
            }
        }
    }

    private static void enforceNearbyDestinationPortsParamValue(Map<String, String> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute())) {
            String includeNearbyDestinationPorts = queryParams.get(ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute());
            if (!Boolean.TRUE.toString().equalsIgnoreCase(includeNearbyDestinationPorts)
                    && !Boolean.FALSE.toString().equalsIgnoreCase(includeNearbyDestinationPorts)) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_DESTINATION_PORTS_PARAM_FORMAT);
            }
        }
    }
}
