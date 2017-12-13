package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.apache.commons.lang3.SerializationUtils;

/**
 * Contains common logic used by RequestConfigurator implementations
 *
 */
public class RequestConfiguratorHelper {

    private static final String COMMA_REGEX_PATTERN_QUOTE = Pattern.quote(",");

    public static Set<String> extractOriginUnlocCodes(Map<String, Object> requestQueryParameters) {
        return extractUnlocCodes(requestQueryParameters, ScheduleSearchRequiredCriteria.ORIGIN_PORT);
    }

    public static Set<String> extractDestinationUnlocCodes(
            Map<String, Object> requestQueryParameters) {
        return extractUnlocCodes(requestQueryParameters,
                ScheduleSearchRequiredCriteria.DESTINATION_PORT);
    }

    public static Set<String> extractUnlocCodes(Map<String, Object> requestQueryParameters,
            ScheduleSearchRequiredCriteria scheduleSearchRequiredCriteria) {
        Set<String> unlocCodes = new HashSet<>();
        if (ScheduleSearchRequiredCriteria.ORIGIN_PORT.equals(scheduleSearchRequiredCriteria) ||
                ScheduleSearchRequiredCriteria.DESTINATION_PORT.equals(
                        scheduleSearchRequiredCriteria)) {
            if (mapContainsKey(requestQueryParameters, scheduleSearchRequiredCriteria.
                    getAttribute())) {
                String originUnlocCodeString = requestQueryParameters.get(
                        scheduleSearchRequiredCriteria.getAttribute()).toString();
                unlocCodes.addAll(Arrays.asList(originUnlocCodeString.split(
                        COMMA_REGEX_PATTERN_QUOTE)));
            }
        }
        return unlocCodes;
    }

    public static void setScacCode(String scacParameter, String scacCode,
            Map<String, Object> carrierQueryParameters) {
        carrierQueryParameters.put(scacParameter, scacCode);
    }

    public static Map<String, Object> buildHandledRequestParameters(
            Map<String, Object> requestQueryParameters,
            String origin,
            String destination) {
        Map<String, Object> clonedRequestQueryParameters = SerializationUtils.clone(
                (HashMap) requestQueryParameters);
        clonedRequestQueryParameters.put(ORIGIN_PORT.getAttribute(), origin);
        clonedRequestQueryParameters.put(DESTINATION_PORT.getAttribute(), destination);
        return clonedRequestQueryParameters;
    }
}
