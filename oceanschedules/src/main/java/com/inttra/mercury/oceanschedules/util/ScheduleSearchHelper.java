package com.inttra.mercury.oceanschedules.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.inttra.mercury.oceanschedules.rto.elastic.searchquery.InternalScheduleSearch;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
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

    public static Object buildInternalScheduleSearchPayload(Set<String> carrierIds, Map<String, String> queryParams) {
        InternalScheduleSearch internalScheduleSearchRTO = InttraScheduleQueryBuilder.buildInternalScheduleSearchQuery(carrierIds, queryParams);
        return internalScheduleSearchRTO;
    }
}
