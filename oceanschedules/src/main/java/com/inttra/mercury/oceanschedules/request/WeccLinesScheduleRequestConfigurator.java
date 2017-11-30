package com.inttra.mercury.oceanschedules.request;

import com.google.common.collect.Multimap;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.ORIGIN_PORT;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.WEEKS_OUT;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.WECC_LINES_REQUEST_DATE_PATTERN;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.*;
import java.util.regex.Pattern;
import org.apache.commons.lang3.SerializationUtils;

/**
 * Consumes a Wecc Lines ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Wecc Lines api specific requirements
 */
public class WeccLinesScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    private static final String COMMA_REGEX_PATTERN_QUOTE = Pattern.quote(",");

    private enum WeccLinesQueryParameters {
        ORIGIN_PORT("originPort"),
        DESTINATION_PORT("destinationPort"),
        SEARCH_DATE("searchDate"),
        SEARCH_DATE_TYPE("searchDateType"),
        DURATION("duration"),
        SCAC("scac");

        private final String param;

        private WeccLinesQueryParameters(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }
    }

    @Override
    public Set<ServiceDiscoveryConfig> apply(ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        Set<String> originUnlocCodes = extractOriginUnlocCodes(requestQueryParameters);
        Set<String> destinationUnlocCodes = extractDestinationUnlocCodes(requestQueryParameters);
        if (!originUnlocCodes.isEmpty() && !destinationUnlocCodes.isEmpty()) {
            Multimap<String, String> originDestinationPermutations = FunctionUtils.
                    calculatePermutations().apply(originUnlocCodes, destinationUnlocCodes);
            serviceDiscoveryConfigs = mapAllQueryParameters(originDestinationPermutations,
                    serviceDiscoveryConfig, requestQueryParameters);
        }
        return serviceDiscoveryConfigs;
    }

    private Set<String> extractOriginUnlocCodes(Map<String, Object> requestQueryParameters) {
        return extractUnlocCodes(requestQueryParameters, ScheduleSearchRequiredCriteria.ORIGIN_PORT);
    }

    private Set<String> extractDestinationUnlocCodes(Map<String, Object> requestQueryParameters) {
        return extractUnlocCodes(requestQueryParameters,
                DESTINATION_PORT);
    }

    private Set<String> extractUnlocCodes(Map<String, Object> requestQueryParameters,
            ScheduleSearchRequiredCriteria scheduleSearchRequiredCriteria) {
        Set<String> unlocCodes = new HashSet<>();
        if (ORIGIN_PORT.equals(scheduleSearchRequiredCriteria) ||
                DESTINATION_PORT.equals(scheduleSearchRequiredCriteria)) {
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

    private Set<ServiceDiscoveryConfig> mapAllQueryParameters(
            Multimap<String, String> originDestinationPermutations,
            ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        if (originDestinationPermutations != null && serviceDiscoveryConfig != null &&
                serviceDiscoveryConfig.getCarrierDataMapping() != null) {
            Map<String, Object> weccLinesQueryParameters = serviceDiscoveryConfig.getQueryParams();
            if (weccLinesQueryParameters == null) {
                weccLinesQueryParameters = new HashMap<>();
            }
            mapSearchDateParameter(requestQueryParameters, weccLinesQueryParameters);
            mapSearchDateTypeParameter(requestQueryParameters, weccLinesQueryParameters);
            mapSearchDateTypeParameter(requestQueryParameters, weccLinesQueryParameters);
            mapDurationParameter(requestQueryParameters, weccLinesQueryParameters);
            Map<String, CarrierData> carrierDataMapping = serviceDiscoveryConfig.
                    getCarrierDataMapping();
            if (carrierDataMapping != null) {
                if (mapContainsKey(carrierDataMapping,
                        serviceDiscoveryConfig.getId())) {
                    CarrierData carrierData = carrierDataMapping.get(serviceDiscoveryConfig.getId());
                    if (carrierData != null) {
                        setScacCode(carrierData.getScacCode(), weccLinesQueryParameters);
                    }
                }
            }
            serviceDiscoveryConfigs = buildServiceDiscoveryConfigPortPermutations(
                    originDestinationPermutations,
                    serviceDiscoveryConfig,
                    weccLinesQueryParameters,
                    requestQueryParameters);
        }
        return serviceDiscoveryConfigs;
    }

    private void mapSearchDateParameter(Map<String, Object> requestQueryParameters,
            Map<String, Object> weccLinesQueryParameters) {
        if (mapContainsKey(requestQueryParameters,
                SEARCH_DATE.getAttribute())) {
            String searchDate = requestQueryParameters.get(SEARCH_DATE.getAttribute()).toString();
            ZonedDateTime searchDateTimeAppend = ZonedDateTime.parse(searchDate,
                    new DateTimeFormatterBuilder().appendPattern(
                            SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute())
                            .parseDefaulting(ChronoField.NANO_OF_DAY, 0L)
                            .toFormatter()
                            .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
            String searchDateTimeString = searchDateTimeAppend.format(DateTimeFormatter.ofPattern(
                    WECC_LINES_REQUEST_DATE_PATTERN.getAttribute()));
            weccLinesQueryParameters.put(WeccLinesQueryParameters.SEARCH_DATE.getParam(),
                    searchDateTimeString);
        }
    }

    private void mapSearchDateTypeParameter(Map<String, Object> requestQueryParameters,
            Map<String, Object> weccLinesQueryParameters) {
        if (mapContainsKey(requestQueryParameters, SEARCH_DATE_TYPE.getAttribute())) {
            weccLinesQueryParameters.put(WeccLinesQueryParameters.SEARCH_DATE_TYPE.getParam(),
                    requestQueryParameters.get(SEARCH_DATE_TYPE.getAttribute()).toString());

        }
    }

    private void mapDurationParameter(Map<String, Object> requestQueryParameters,
            Map<String, Object> weccLinesQueryParameters) {
        if (mapContainsKey(requestQueryParameters, WEEKS_OUT.getAttribute())) {
            weccLinesQueryParameters.put(WeccLinesQueryParameters.DURATION.getParam(),
                    requestQueryParameters.get(WEEKS_OUT.getAttribute()).toString());
        }
    }

    private void setScacCode(String scacCode, Map<String, Object> weccLinesQueryParameters) {
        weccLinesQueryParameters.put(WeccLinesQueryParameters.SCAC.getParam(), scacCode);
    }

    /**
     * builds multiple ServiceDiscoveryConfig objects based on permutations, if
     * any, to support nearby origin and destination ports
     *
     * @param originDestinationPermutations
     * @param serviceDiscoveryConfig
     * @param weccLinesQueryParameters
     * @return
     */
    private Set<ServiceDiscoveryConfig> buildServiceDiscoveryConfigPortPermutations(
            Multimap<String, String> originDestinationPermutations,
            ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> weccLinesQueryParameters,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        if (originDestinationPermutations != null && weccLinesQueryParameters != null) {
            originDestinationPermutations.keySet().stream().forEach((String origin) -> {
                Collection<String> destinationValues = originDestinationPermutations.get(origin);
                destinationValues.stream().forEach((String destination) -> {
                    ServiceDiscoveryConfig serviceDiscoveryConfigClone = SerializationUtils.clone(
                            serviceDiscoveryConfig);
                    Map<String, Object> clonedHamburgSudQueryParameters = SerializationUtils.clone(
                            (HashMap) weccLinesQueryParameters);
                    setOriginPortParameter(origin, clonedHamburgSudQueryParameters);
                    setDestinationPortParameter(destination, clonedHamburgSudQueryParameters);
                    serviceDiscoveryConfigClone.setQueryParams(clonedHamburgSudQueryParameters);
                    serviceDiscoveryConfigClone.setHandledRequestParameters(
                            buildHandledRequestParameters(requestQueryParameters, origin,
                                    destination));
                    serviceDiscoveryConfigs.add(serviceDiscoveryConfigClone);
                });
            });
        }
        return serviceDiscoveryConfigs;
    }

    private Map<String, Object> buildHandledRequestParameters(
            Map<String, Object> requestQueryParameters,
            String origin,
            String destination) {
        Map<String, Object> clonedRequestQueryParameters = SerializationUtils.clone(
                (HashMap) requestQueryParameters);
        clonedRequestQueryParameters.put(ORIGIN_PORT.getAttribute(), origin);
        clonedRequestQueryParameters.put(DESTINATION_PORT.getAttribute(), destination);
        return clonedRequestQueryParameters;
    }

    private void setOriginPortParameter(String originUnlocCode,
            Map<String, Object> weccLinesQueryParameters) {
        weccLinesQueryParameters.put(WeccLinesQueryParameters.ORIGIN_PORT.getParam(),
                originUnlocCode.toLowerCase());
    }

    private void setDestinationPortParameter(String destinationUnlocCode,
            Map<String, Object> weccLinesQueryParameters) {
        weccLinesQueryParameters.put(WeccLinesQueryParameters.DESTINATION_PORT.getParam(),
                destinationUnlocCode.toLowerCase());
    }
}
