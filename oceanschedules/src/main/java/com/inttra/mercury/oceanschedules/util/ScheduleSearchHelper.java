package com.inttra.mercury.oceanschedules.util;

import com.inttra.mercury.oceanschedules.exception.MercuryOSRequestException;
import com.inttra.mercury.oceanschedules.rto.LocationSearch;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.InternalScheduleSearch;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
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

    private static final SimpleDateFormat SCHEDULE_QUERY_PARAM_DATE_FORMAT = new SimpleDateFormat(TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute());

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
    }

    private static void resolveRequiredQueryParams(MultivaluedMap<String, String> filterMap, Map<String, String> queryParams) throws MercuryOSRequestException {
        for (ScheduleSearchRequiredCriteria scheduleSearchRequiredCriteria : ScheduleSearchRequiredCriteria.values()) {
            if (FunctionUtils.mapContainsKey(filterMap, scheduleSearchRequiredCriteria.getAttribute())) {
                String requiredParam = filterMap.getFirst(scheduleSearchRequiredCriteria.getAttribute());
                if (null != requiredParam && !requiredParam.isEmpty()) {
                    queryParams.put(scheduleSearchRequiredCriteria.getAttribute(), requiredParam);
                } else {
                    throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
                }
            } else {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.MISSING_REQUIRED_QUERY_PARAM);
            }
        }
        enforceSearchByTypeParamValue(queryParams);
        enforceSearchDateFormat(queryParams);
    }

    public static Object buildInternalScheduleSearchPayload(Set<String> carrierIds, Map<String, String> queryParams) {
        InternalScheduleSearch internalScheduleSearchRTO = InttraScheduleQueryBuilder.buildInternalScheduleSearchQuery(carrierIds, queryParams);
        return internalScheduleSearchRTO;
    }

    private static void enforceSearchByTypeParamValue(Map<String, String> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute())) {
            String searchDateType = queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute());
            if (!searchDateType.equalsIgnoreCase(LocationSearch.SearchDateType.ByDepartureDate.name())
                    && !searchDateType.equalsIgnoreCase(LocationSearch.SearchDateType.ByArrivalDate.name())) {
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_TYPE);
            }
        }
    }

    private static void enforceSearchDateFormat(Map<String, String> queryParams) {
        if (FunctionUtils.mapContainsKey(queryParams, ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute())) {
            String searchDate = queryParams.get(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute());
            if (null != searchDate) {
                try {
                    SCHEDULE_QUERY_PARAM_DATE_FORMAT.setLenient(false);
                    Date date = SCHEDULE_QUERY_PARAM_DATE_FORMAT.parse(searchDate);
                    if (searchDate.equals(SCHEDULE_QUERY_PARAM_DATE_FORMAT.format(date))) {
                        return;
                    }
                } catch (ParseException pe) {
                    log.error("Encountered ParseException -> ", pe);
                }
                throw new MercuryOSRequestException(MercuryOSRequestException.MER_OSREQ_EX.INVALID_SEARCH_DATE_FORMAT);
            }
        }
    }
}
