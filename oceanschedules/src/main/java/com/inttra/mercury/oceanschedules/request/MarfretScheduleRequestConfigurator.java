package com.inttra.mercury.oceanschedules.request;

import com.google.common.collect.Multimap;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import static com.inttra.mercury.oceanschedules.request.RequestConfiguratorHelper.buildHandledRequestParameters;
import static com.inttra.mercury.oceanschedules.request.RequestConfiguratorHelper.extractUnlocCodes;
import static com.inttra.mercury.oceanschedules.request.RequestConfiguratorHelper.setScacCode;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.SEARCH_DATE;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.WEEKS_OUT;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;

import static com.inttra.mercury.oceanschedules.util.TimeAttribute.MARFRET_REQUEST_DATE_PATTERN;
import static com.inttra.mercury.oceanschedules.util.TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN;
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
 * Consumes a Marfret ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Marfret api specific requirements
 */
public class MarfretScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    private static final String COMMA_REGEX_PATTERN_QUOTE = Pattern.quote(",");

    private enum MarfretQueryParameters {
        ORIGIN_PORT("originPort"),
        DESTINATION_PORT("destinationPort"),
        SEARCH_DATE("searchDate"),
        SEARCH_DATE_TYPE("searchDateType"),
        WEEKS_OUT("weeksOut"),
        SCAC("scac");

        private final String param;

        private MarfretQueryParameters(String param) {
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
        Set<String> originUnlocCodes = extractUnlocCodes(requestQueryParameters,
                ScheduleSearchRequiredCriteria.ORIGIN_PORT);
        Set<String> destinationUnlocCodes = extractUnlocCodes(requestQueryParameters,
                ScheduleSearchRequiredCriteria.DESTINATION_PORT);
        if (!originUnlocCodes.isEmpty() && !destinationUnlocCodes.isEmpty()) {
            Multimap<String, String> originDestinationPermutations = FunctionUtils.
                    calculatePermutations().apply(originUnlocCodes, destinationUnlocCodes);
            serviceDiscoveryConfigs = mapAllQueryParameters(originDestinationPermutations,
                    serviceDiscoveryConfig, requestQueryParameters);
        }
        return serviceDiscoveryConfigs;
    }

    private Set<ServiceDiscoveryConfig> mapAllQueryParameters(
            Multimap<String, String> originDestinationPermutations,
            ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        if (originDestinationPermutations != null && serviceDiscoveryConfig != null &&
                serviceDiscoveryConfig.getCarrierDataMapping() != null) {
            Map<String, Object> marfretQueryParameters = serviceDiscoveryConfig.getQueryParams();
            if (marfretQueryParameters == null) {
                marfretQueryParameters = new HashMap<>();
            }
            mapSearchDateParameter(requestQueryParameters, marfretQueryParameters);
            mapSearchDateTypeParameter(requestQueryParameters, marfretQueryParameters);
            mapSearchDateTypeParameter(requestQueryParameters, marfretQueryParameters);
            mapWeeksOutParameter(requestQueryParameters, marfretQueryParameters);
            Map<String, CarrierData> carrierDataMapping = serviceDiscoveryConfig.
                    getCarrierDataMapping();
            if (carrierDataMapping != null) {
                if (mapContainsKey(carrierDataMapping,
                        serviceDiscoveryConfig.getId())) {
                    CarrierData carrierData = carrierDataMapping.get(serviceDiscoveryConfig.getId());
                    if (carrierData != null) {
                        setScacCode(MarfretQueryParameters.SCAC.getParam(),
                                carrierData.getScacCode(), marfretQueryParameters);
                    }
                }
            }
            serviceDiscoveryConfigs = buildServiceDiscoveryConfigPortPermutations(
                    originDestinationPermutations,
                    serviceDiscoveryConfig,
                    marfretQueryParameters,
                    requestQueryParameters);
        }
        return serviceDiscoveryConfigs;
    }

    private void mapSearchDateParameter(Map<String, Object> requestQueryParameters,
                                        Map<String, Object> marfretQueryParameters) {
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
                    MARFRET_REQUEST_DATE_PATTERN.getAttribute()));
            marfretQueryParameters.put(MarfretQueryParameters.SEARCH_DATE.getParam(),
                    searchDateTimeString);
        }
    }

    private void mapSearchDateTypeParameter(Map<String, Object> requestQueryParameters,
                                            Map<String, Object> marfretQueryParameters) {
        if (mapContainsKey(requestQueryParameters, SEARCH_DATE_TYPE.getAttribute())) {
            marfretQueryParameters.put(MarfretQueryParameters.SEARCH_DATE_TYPE.getParam(),
                    requestQueryParameters.get(SEARCH_DATE_TYPE.getAttribute()).toString());

        }
    }

    private void mapWeeksOutParameter(Map<String, Object> requestQueryParameters,
                                      Map<String, Object> marfretQueryParameters) {
        if (mapContainsKey(requestQueryParameters, WEEKS_OUT.getAttribute())) {
            marfretQueryParameters.put(MarfretQueryParameters.WEEKS_OUT.getParam(),
                    requestQueryParameters.get(WEEKS_OUT.getAttribute()).toString());
        }
    }

    /**
     * builds multiple ServiceDiscoveryConfig objects based on permutations, if
     * any, to support nearby origin and destination ports
     *
     * @param originDestinationPermutations
     * @param serviceDiscoveryConfig
     * @param marfretQueryParameters
     * @return
     */
    private Set<ServiceDiscoveryConfig> buildServiceDiscoveryConfigPortPermutations(
            Multimap<String, String> originDestinationPermutations,
            ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> marfretQueryParameters,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        if (originDestinationPermutations != null && marfretQueryParameters != null) {
            originDestinationPermutations.keySet().stream().forEach((String origin) -> {
                Collection<String> destinationValues = originDestinationPermutations.get(origin);
                destinationValues.stream().forEach((String destination) -> {
                    ServiceDiscoveryConfig serviceDiscoveryConfigClone = SerializationUtils.clone(
                            serviceDiscoveryConfig);
                    Map<String, Object> clonedMarfretQueryParameters = SerializationUtils.clone(
                            (HashMap) marfretQueryParameters);
                    setOriginPortParameter(origin, clonedMarfretQueryParameters);
                    setDestinationPortParameter(destination, clonedMarfretQueryParameters);
                    serviceDiscoveryConfigClone.setQueryParams(clonedMarfretQueryParameters);
                    serviceDiscoveryConfigClone.setHandledRequestParameters(
                            buildHandledRequestParameters(requestQueryParameters, origin,
                                    destination));
                    serviceDiscoveryConfigs.add(serviceDiscoveryConfigClone);
                });
            });
        }
        return serviceDiscoveryConfigs;
    }

    private void setOriginPortParameter(String originUnlocCode,
                                        Map<String, Object> marfretQueryParameters) {
        marfretQueryParameters.put(MarfretQueryParameters.ORIGIN_PORT.getParam(),
                originUnlocCode.toLowerCase());
    }

    private void setDestinationPortParameter(String destinationUnlocCode,
                                             Map<String, Object> marfretQueryParameters) {
        marfretQueryParameters.put(MarfretQueryParameters.DESTINATION_PORT.getParam(),
                destinationUnlocCode.toLowerCase());
    }
}
