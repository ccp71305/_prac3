package com.inttra.mercury.oceanschedules.request;

import com.google.common.collect.Multimap;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.DESTINATION_PORT;
import static com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria.ORIGIN_PORT;
import com.inttra.mercury.oceanschedules.util.TimeAttribute;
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
 * Consumes a Hamburg Sud ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Hamburg Sud api specific requirements
 */
public class HamburgSudScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    private static final String GENERAL_PURPOSE_EQUIPMENT_TYPE = "GeneralPurpose";
    private static final String GENERAL_CARGO_TYPE = "General";
    private static final int QUERY_RESULT_LIMIT = 20;
    private static final String COMMA_REGEX_PATTERN_QUOTE = Pattern.quote(",");

    private enum HamburgSudQueryParameters {
        FROM("from"),
        TO("to"),
        SEARCH_DATE("searchDate"),
        DATE_QUALIFIER("dateQualifier"),
        LIMIT("limit"),
        DIRECT_ONLY("directOnly"),
        EQUIPMENT_SIZE("equipmentSize"),
        EQUIPMENT_TYPE("equipmentType"),
        CARGO_TYPE("cargoType"),
        SCAC("scac");

        private final String param;

        private HamburgSudQueryParameters(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }
    }

    private enum DateQualifier {
        earliestDeparture, latestArrival;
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
                ScheduleSearchRequiredCriteria.DESTINATION_PORT);
    }

    private Set<String> extractUnlocCodes(Map<String, Object> requestQueryParameters,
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

    private Set<ServiceDiscoveryConfig> mapAllQueryParameters(
            Multimap<String, String> originDestinationPermutations,
            ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        if (originDestinationPermutations != null && serviceDiscoveryConfig != null &&
                serviceDiscoveryConfig.getCarrierDataMapping() != null) {
            Map<String, Object> hamburgSudQueryParameters = serviceDiscoveryConfig.getQueryParams();
            if (hamburgSudQueryParameters == null) {
                hamburgSudQueryParameters = new HashMap<>();
            }
            mapSearchDateParameter(requestQueryParameters, hamburgSudQueryParameters);
            mapDateQualifierParameter(requestQueryParameters, hamburgSudQueryParameters);
            mapEquipmentSize(requestQueryParameters, hamburgSudQueryParameters);
            mapEquipmentType(hamburgSudQueryParameters);
            mapCargoType(hamburgSudQueryParameters);
            setLimit(hamburgSudQueryParameters);
            setDirectOnly(requestQueryParameters, hamburgSudQueryParameters);
            Map<String, CarrierData> carrierDataMapping =
                    serviceDiscoveryConfig.getCarrierDataMapping();
            if (carrierDataMapping != null) {
                if (mapContainsKey(carrierDataMapping,
                        serviceDiscoveryConfig.getId())) {
                    CarrierData carrierData = carrierDataMapping.get(serviceDiscoveryConfig.
                            getId());
                    if (carrierData != null) {
                        setScacCode(carrierData.getScacCode(), hamburgSudQueryParameters);
                    }
                }
            }
            serviceDiscoveryConfigs = buildServiceDiscoveryConfigPortPermutations(
                    originDestinationPermutations,
                    serviceDiscoveryConfig,
                    hamburgSudQueryParameters,
                    requestQueryParameters);
        }
        return serviceDiscoveryConfigs;
    }

    private void mapSearchDateParameter(Map<String, Object> requestQueryParameters,
            Map<String, Object> hamburgSudQueryParameters) {
        if (mapContainsKey(requestQueryParameters,
                ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute())) {
            String searchDate = requestQueryParameters.get(
                    ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute()).toString();
            ZonedDateTime searchDateTimeAppend = ZonedDateTime.parse(searchDate,
                    new DateTimeFormatterBuilder().appendPattern(
                            TimeAttribute.SCHEDULE_QUERY_DATE_RANGE_PATTERN.getAttribute())
                            .parseDefaulting(ChronoField.NANO_OF_DAY, 0L)
                            .toFormatter()
                            .withZone(ZoneId.of(TimeAttribute.ZONE_ID_UTC.getAttribute())));
            String searchDateTimeString = searchDateTimeAppend.format(DateTimeFormatter.ofPattern(
                    TimeAttribute.HAMBURG_SUD_DATE_PATTERN.getAttribute()));
            hamburgSudQueryParameters.put(HamburgSudQueryParameters.SEARCH_DATE.getParam(),
                    searchDateTimeString);
        }
    }

    private void mapDateQualifierParameter(Map<String, Object> requestQueryParameters,
            Map<String, Object> hamburgSudQueryParameters) {
        if (mapContainsKey(requestQueryParameters,
                ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute())) {
            String searchDateType = requestQueryParameters.get(
                    ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute()).toString();
            if (SearchDateType.ByArrivalDate.name().equalsIgnoreCase(searchDateType)) {
                hamburgSudQueryParameters.put(HamburgSudQueryParameters.DATE_QUALIFIER.getParam(),
                        DateQualifier.latestArrival);
            } else if (SearchDateType.ByDepartureDate.name().equalsIgnoreCase(searchDateType)) {
                hamburgSudQueryParameters.put(HamburgSudQueryParameters.DATE_QUALIFIER.getParam(),
                        DateQualifier.earliestDeparture);
            }
        }
    }

    private void mapEquipmentSize(Map<String, Object> requestQueryParameters,
            Map<String, Object> hamburgSudQueryParameters) {
        //valus are 20 and 40 if requested, by default all sizes will be searched, hence, do nothing and return
    }

    private void mapEquipmentType(Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.EQUIPMENT_TYPE.getParam(),
                GENERAL_PURPOSE_EQUIPMENT_TYPE);
    }

    private void mapCargoType(Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.CARGO_TYPE.getParam(),
                GENERAL_CARGO_TYPE);
    }

    private void setLimit(Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.
                put(HamburgSudQueryParameters.LIMIT.getParam(), QUERY_RESULT_LIMIT);
    }

    private void setDirectOnly(Map<String, Object> requestQueryParameters,
            Map<String, Object> hamburgSudQueryParameters) {
        if (mapContainsKey(requestQueryParameters,
                ScheduleSearchOptionalCriteria.DIRECT_ONLY.getAttribute())) {
            Boolean directOnly = Boolean.parseBoolean(requestQueryParameters.get(
                    ScheduleSearchOptionalCriteria.DIRECT_ONLY.getAttribute()).toString());
            hamburgSudQueryParameters.put(HamburgSudQueryParameters.DIRECT_ONLY.getParam(),
                    directOnly);
        }
    }

    private void setScacCode(String scacCode, Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.SCAC.getParam(), scacCode);
    }

    /**
     * builds multiple ServiceDiscoveryConfig objects based on permutations, if
     * any, to support nearby origin and destination ports
     *
     * @param originDestinationPermutations
     * @param serviceDiscoveryConfig
     * @param hamburgSudQueryParameters
     * @return
     */
    private Set<ServiceDiscoveryConfig> buildServiceDiscoveryConfigPortPermutations(
            Multimap<String, String> originDestinationPermutations,
            ServiceDiscoveryConfig serviceDiscoveryConfig,
            Map<String, Object> hamburgSudQueryParameters,
            Map<String, Object> requestQueryParameters) {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        if (originDestinationPermutations != null && hamburgSudQueryParameters != null) {
            originDestinationPermutations.keySet().stream().forEach((String origin) -> {
                Collection<String> destinationValues = originDestinationPermutations.get(origin);
                destinationValues.stream().forEach((String destination) -> {
                    ServiceDiscoveryConfig serviceDiscoveryConfigClone = SerializationUtils.clone(
                            serviceDiscoveryConfig);
                    Map<String, Object> clonedHamburgSudQueryParameters = SerializationUtils.clone(
                            (HashMap) hamburgSudQueryParameters);
                    setFromParameter(origin, clonedHamburgSudQueryParameters);
                    setToParameter(destination, clonedHamburgSudQueryParameters);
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

    private void setFromParameter(String fromUnlocCode,
            Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.FROM.getParam(), fromUnlocCode.
                toLowerCase());
    }

    private void setToParameter(String toUnlocCode, Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.TO.getParam(), toUnlocCode.
                toLowerCase());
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
}
