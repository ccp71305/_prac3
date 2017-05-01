package com.inttra.mercury.oceanschedules.util;

import java.util.Arrays;
import java.util.List;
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

    public ScheduleSearchHelper() {
    }

    public static List<String> resolveRequestedScacCodes(MultivaluedMap<String, String> filterMap) {
        List<String> requestedScacCodes;
        List<String> scacCodeEnumValues = Stream.of(ScacCode.values())
                .map((ScacCode value) -> {
                    return value.getCode().toLowerCase();
                })
                .collect(Collectors.toList());
        if (null != filterMap && null != filterMap.get(ScheduleSearchCriteria.SCAC.getAttribute()) && !filterMap.get(ScheduleSearchCriteria.SCAC.getAttribute()).isEmpty()) {
            String scacQueryParam = filterMap.get(ScheduleSearchCriteria.SCAC.getAttribute()).get(0);
            //filter out empty and non-valid scac codes
            requestedScacCodes = Arrays.asList(scacQueryParam.split(Pattern.quote(","))).stream()
                    .filter((String scac) -> !scac.isEmpty() && scacCodeEnumValues.contains(scac))
                    .collect(Collectors.toList());
            if (null == requestedScacCodes || requestedScacCodes.isEmpty()) {
                log.debug("No valid scac codes found in scac query param");
                return null;
            }
        } //if query param contains no scac code values, add all carriers api services
        else {
            requestedScacCodes = scacCodeEnumValues;
        }
        return requestedScacCodes;
    }
}
