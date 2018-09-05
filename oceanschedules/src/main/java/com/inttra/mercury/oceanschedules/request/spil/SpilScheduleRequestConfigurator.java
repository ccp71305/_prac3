package com.inttra.mercury.oceanschedules.request.spil;

import com.google.common.collect.Multimap;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.request.ApiRequestConfiguratorFunction;
import static com.inttra.mercury.oceanschedules.request.RequestConfiguratorHelper.buildHandledRequestParameters;
import static com.inttra.mercury.oceanschedules.request.RequestConfiguratorHelper.extractUnlocCodes;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.WEEKS_OUT;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.ZONE_ID_UTC;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.temporal.ChronoField;
import java.util.*;
import org.apache.commons.lang3.SerializationUtils;

/**
 * Consumes a Wecc Lines ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Wecc Lines api specific requirements
 */
public class SpilScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    private static final String SPIL_REQUEST_DATE_PATTERN = "yyyyMMdd";
    private static final DateTimeFormatter SPIL_REQUEST_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(SPIL_REQUEST_DATE_PATTERN);
    private static final DateTimeFormatter DATE_TIME_FORMATTER = new DateTimeFormatterBuilder()
            .appendPattern(SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute())
            .parseDefaulting(ChronoField.NANO_OF_DAY, 0L)
            .toFormatter().withZone(ZoneId.of(ZONE_ID_UTC.getAttribute()));
    private static final String REQUEST_PLATFORM = "inttra";

    @Override
    public Set<ServiceDiscoveryConfig> apply(ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        Set<String> originUnlocCodes = extractUnlocCodes(requestQueryParameters, ScheduleSearchRequiredCriteria.ORIGIN_PORT);
        Set<String> destinationUnlocCodes = extractUnlocCodes(requestQueryParameters, ScheduleSearchRequiredCriteria.DESTINATION_PORT);
        if (!originUnlocCodes.isEmpty() && !destinationUnlocCodes.isEmpty()) {
            Multimap<String, String> originDestinationPermutations = FunctionUtils.calculatePermutations().apply(originUnlocCodes, destinationUnlocCodes);
            serviceDiscoveryConfigs = mapAllQueryParameters(originDestinationPermutations, serviceDiscoveryConfig, requestQueryParameters);
        }
        return serviceDiscoveryConfigs;
    }

    private Set<ServiceDiscoveryConfig> mapAllQueryParameters(Multimap<String, String> originDestinationPermutations,
            ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        if (originDestinationPermutations != null && serviceDiscoveryConfig != null) {
            serviceDiscoveryConfigs = buildServiceDiscoveryConfigPortPermutations(originDestinationPermutations, serviceDiscoveryConfig, requestQueryParameters);
        }
        return serviceDiscoveryConfigs;
    }

    /**
     * builds multiple ServiceDiscoveryConfig objects based on permutations, if
     * any, to support nearby origin and destination ports
     *
     * @param originDestinationPermutations
     * @param serviceDiscoveryConfig
     * @param weccLinesQueryParameters
     * @return set of configured service discovery config objects
     */
    private Set<ServiceDiscoveryConfig> buildServiceDiscoveryConfigPortPermutations(
            Multimap<String, String> originDestinationPermutations,
            ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        originDestinationPermutations.keySet().stream().forEach((String origin) -> {
            SpilRequestBody spilRequestBody = buildSpilRequestBodyWithoutLocation(requestQueryParameters);
            Collection<String> destinationValues = originDestinationPermutations.get(origin);
            destinationValues.stream().forEach((String destination) -> {
                ServiceDiscoveryConfig serviceDiscoveryConfigClone = SerializationUtils.clone(serviceDiscoveryConfig);
                SpilRequestBody clonedRequestBody = SerializationUtils.clone(spilRequestBody);
                clonedRequestBody.setUnLoadPortId(origin.toUpperCase());
                clonedRequestBody.setUnDiscPortId(destination.toUpperCase());
                serviceDiscoveryConfigClone.setPayload(clonedRequestBody);
                serviceDiscoveryConfigClone.setHandledRequestParameters(buildHandledRequestParameters(requestQueryParameters, origin, destination));
                serviceDiscoveryConfigs.add(serviceDiscoveryConfigClone);
            });
        });

        return serviceDiscoveryConfigs;
    }

    private SpilRequestBody buildSpilRequestBodyWithoutLocation(Map<String, Object> requestQueryParameters) {
        SpilRequestBody spilRequestBody = new SpilRequestBody();
        mapStartAndEndDate(requestQueryParameters, spilRequestBody);
        spilRequestBody.setPlatform(REQUEST_PLATFORM);
        return spilRequestBody;
    }

    private void mapStartAndEndDate(Map<String, Object> requestQueryParameters, SpilRequestBody spilRequestBody) {
        if (mapContainsKey(requestQueryParameters, SEARCH_DATE.getAttribute())) {
            String searchDate = requestQueryParameters.get(SEARCH_DATE.getAttribute()).toString();
            ZonedDateTime searchDateTimeAppend = ZonedDateTime.parse(searchDate, DATE_TIME_FORMATTER);
            spilRequestBody.setStartDate(searchDateTimeAppend.format(SPIL_REQUEST_DATE_TIME_FORMATTER));
            spilRequestBody.setEndDate(searchDateTimeAppend.plusWeeks(resolveWeeksOut(requestQueryParameters)).format(SPIL_REQUEST_DATE_TIME_FORMATTER));
        }
    }

    private long resolveWeeksOut(Map<String, Object> requestQueryParameters) {
        if (mapContainsKey(requestQueryParameters, WEEKS_OUT.getAttribute())) {
            return Long.parseLong(requestQueryParameters.get(WEEKS_OUT.getAttribute()).toString());
        }
        return 0L;
    }
}
