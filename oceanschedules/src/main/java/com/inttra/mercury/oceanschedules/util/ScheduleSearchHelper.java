package com.inttra.mercury.oceanschedules.util;

import com.google.common.base.Strings;
import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.WEC_LINES_SCHEDULE_DATE_PATTERN;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.convertToZonedDateTimeByPattern;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.ws.rs.core.MultivaluedMap;
import lombok.extern.slf4j.Slf4j;

/**
 * Helper class for resolving valid values from query params used in searching
 * for schedule data
 */
@Slf4j
public class ScheduleSearchHelper {

    public ScheduleSearchHelper() {
    }

    /**
     * This helper method splits a comma separated list of scac codes, and uppercases them, into a list of String objects
     *
     * @param scacQueryParam comma separated string of scac codes
     * @return
     */
    public static List<String> splitScacCodeStringToUppercase(String scacQueryParam) {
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

    public static Map<String, Object> resolveAllQueryParameters(
            MultivaluedMap<String, String> filterMap) {
        if (null != filterMap) {
            Map<String, Object> queryParams = new HashMap<>();
            resolveRequiredQueryParams(filterMap, queryParams);
            resolveOptionalQueryParams(filterMap, queryParams);
            return queryParams;
        }
        return null;
    }

    public static ZonedDateTime verifyAndParseDate(String terminalCutoff, TimeAttribute datePattern) {
        if (enforceDatePattern(terminalCutoff, datePattern)) {
            return convertToZonedDateTimeByPattern().apply(terminalCutoff,
                    WEC_LINES_SCHEDULE_DATE_PATTERN);
        }
        return null;
    }

    public static boolean enforceDatePattern(String date, TimeAttribute timeAttribute) {
        if (date != null) {
            try {
                SimpleDateFormat scheduleQueryParamDateFormat = new SimpleDateFormat(timeAttribute.
                        getAttribute());
                scheduleQueryParamDateFormat.setLenient(false);
                Date checkDate = scheduleQueryParamDateFormat.parse(date);
                if (date.equals(scheduleQueryParamDateFormat.format(checkDate))) {
                    return true;
                }
            } catch (ParseException pe) {
                log.error("Encountered ParseException parsing string " + date, pe);
            }
        }
        return false;
    }

    private static void resolveOptionalQueryParams(MultivaluedMap<String, String> filterMap,
            Map<String, Object> queryParams) {
        for (ScheduleSearchOptionalCriteria scheduleSearchOptionalCriteria
                : ScheduleSearchOptionalCriteria.values()) {
            if (FunctionUtils.mapContainsKey(filterMap, scheduleSearchOptionalCriteria.
                    getAttribute())) {
                String optionalParam = filterMap.getFirst(scheduleSearchOptionalCriteria.
                        getAttribute());
                if (null != optionalParam && !optionalParam.isEmpty()) {
                    queryParams.put(scheduleSearchOptionalCriteria.getAttribute(), optionalParam);
                }
            }
        }
        enforceNearbyOriginPortsParamValue(queryParams);
        enforceNearbyDestinationPortsParamValue(queryParams);
    }

    private static void resolveRequiredQueryParams(MultivaluedMap<String, String> filterMap,
            Map<String, Object> queryParams) throws MercuryOSRequestException {
        for (ScheduleSearchRequiredCriteria scheduleSearchRequiredCriteria
                : ScheduleSearchRequiredCriteria.values()) {
            if (FunctionUtils.mapContainsKey(filterMap, scheduleSearchRequiredCriteria.
                    getAttribute()) &&
                    !Strings.isNullOrEmpty(filterMap.getFirst(scheduleSearchRequiredCriteria.
                            getAttribute()))) {
                queryParams.put(scheduleSearchRequiredCriteria.getAttribute(), filterMap.getFirst(
                        scheduleSearchRequiredCriteria.getAttribute()));
            } else {
                throw new MercuryOSRequestException(
                        MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
            }
        }
        enforceSearchByTypeParamValue(queryParams);
        enforceRequestDateFormat(queryParams);
    }

    public static boolean isIncludingNearbyOriginPorts(Map<String, Object> queryParams) {
        String includeNearbyOriginPortsParam =
                ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute();
        if (FunctionUtils.mapContainsKey(queryParams, includeNearbyOriginPortsParam)) {
            return Boolean.parseBoolean(queryParams.get(includeNearbyOriginPortsParam).toString());
        } else {
            return false;
        }
    }

    public static boolean isIncludingNearbyDestinationPorts(Map<String, Object> queryParams) {
        String includeNearbyDestinationPortsParam =
                ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute();
        if (FunctionUtils.mapContainsKey(queryParams, includeNearbyDestinationPortsParam)) {
            return Boolean.parseBoolean(queryParams.get(includeNearbyDestinationPortsParam).
                    toString());
        } else {
            return false;
        }
    }

    private static void enforceSearchByTypeParamValue(Map<String, Object> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams,
                ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute())) {
            String searchDateType = queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.
                    getAttribute()).toString();
            if (!searchDateType.equalsIgnoreCase(SearchDateType.ByDepartureDate.name()) &&
                    !searchDateType.equalsIgnoreCase(SearchDateType.ByArrivalDate.name())) {
                throw new MercuryOSRequestException(
                        MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_TYPE);
            }
        }
    }

    private static void enforceRequestDateFormat(Map<String, Object> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.SEARCH_DATE.
                getAttribute()) &&
                null != queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute())) {
            String searchDate = queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE.
                    getAttribute()).toString();
            if (!enforceDatePattern(searchDate, TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN)) {
                throw new MercuryOSRequestException(
                        MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_FORMAT);
            }
        }
    }

    private static void enforceNearbyOriginPortsParamValue(Map<String, Object> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams,
                ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute())) {
            String includeNearbyOriginPorts = queryParams.get(
                    ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_ORIGIN_PORTS.getAttribute()).
                    toString();
            if (!Boolean.TRUE.toString().equalsIgnoreCase(includeNearbyOriginPorts) &&
                    !Boolean.FALSE.toString().equalsIgnoreCase(includeNearbyOriginPorts)) {
                throw new MercuryOSRequestException(
                        MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_ORIGIN_PORTS_PARAM_FORMAT);
            }
        }
    }

    private static void enforceNearbyDestinationPortsParamValue(Map<String, Object> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams,
                ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute())) {
            String includeNearbyDestinationPorts = queryParams.get(
                    ScheduleSearchOptionalCriteria.INCLUDE_NEARBY_DESTINATION_PORTS.getAttribute()).
                    toString();
            if (!Boolean.TRUE.toString().equalsIgnoreCase(includeNearbyDestinationPorts) &&
                    !Boolean.FALSE.toString().equalsIgnoreCase(includeNearbyDestinationPorts)) {
                throw new MercuryOSRequestException(
                        MercuryOSRequestException.MER_OSREQ_EX.INVALID_NEARBY_DESTINATION_PORTS_PARAM_FORMAT);
            }
        }
    }

    public static <T> T getQueryParameterValue(Map<String, Object> queryParams, String key,
            Class<T> parameterClass) {
        if (queryParams == null || key == null || parameterClass == null) {
            return null;
        }
        try {
            return parameterClass.cast(queryParams.get(key));
        } catch (ClassCastException e) {
            log.error("Invalid cast. Expecting {} but found {}", parameterClass.getName(),
                    queryParams.get(key).getClass().getName());
            return null;
        }
    }
}
