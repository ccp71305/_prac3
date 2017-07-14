package com.inttra.mercury.oceanschedules.request;

import com.google.common.collect.Lists;
import com.google.common.collect.Multimap;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.regex.Pattern;
import org.apache.commons.lang3.SerializationUtils;

/**
 * Consumes a Hamburg Sud ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Hamburg Sud api specific requirements
 *
 */
public class HamburgSudScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    private static final String GENERAL_PURPOSE_EQUIPMENT_TYPE = "GeneralPurpose";
    private static final String GENERAL_CARGO_TYPE = "General";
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
    public List<ServiceDiscoveryConfig> apply(ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> requestQueryParameters) {
        List<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new ArrayList<>();
        List<String> originUnlocCodes = extractOriginUnlocCodes(requestQueryParameters);
        List<String> destinationUnlocCodes = extractDestinationUnlocCodes(requestQueryParameters);
        if(!originUnlocCodes.isEmpty() && !destinationUnlocCodes.isEmpty()) {
            Multimap<String, String> originDestinationPermutations = FunctionUtils.calculatePermutations().apply(originUnlocCodes, destinationUnlocCodes);
            serviceDiscoveryConfigs.addAll(mapAllQueryParameters(originDestinationPermutations, serviceDiscoveryConfig, requestQueryParameters));
        }
        return serviceDiscoveryConfigs;
    }

    private List<String> extractOriginUnlocCodes(Map<String, Object> requestQueryParameters) {
        List<String> originUnlocCodes = new ArrayList<>();
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute())) {
            String originUnlocCodeString = requestQueryParameters.get(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute()).toString();
            originUnlocCodes.addAll(Arrays.asList(originUnlocCodeString.split(COMMA_REGEX_PATTERN_QUOTE)));
        }
        return originUnlocCodes;
    }

    private List<String> extractDestinationUnlocCodes(Map<String, Object> requestQueryParameters) {
        List<String> destinationUnlocCodes = new ArrayList<>();
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute())) {
            String destinationUnlocCodeString = requestQueryParameters.get(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute()).toString();
            destinationUnlocCodes.addAll(Arrays.asList(destinationUnlocCodeString.split(COMMA_REGEX_PATTERN_QUOTE)));
        }
        return destinationUnlocCodes;
    }

    private List<ServiceDiscoveryConfig> mapAllQueryParameters(Multimap<String, String> originDestinationPermutations, ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> requestQueryParameters) {
        List<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new ArrayList<>();
        if(originDestinationPermutations != null && serviceDiscoveryConfig != null && serviceDiscoveryConfig.getScacCodeMapping() != null) {
            Map<String, Object> hamburgSudQueryParameters = serviceDiscoveryConfig.getQueryParams();
            if(hamburgSudQueryParameters == null) {
                hamburgSudQueryParameters = new HashMap<>();
            }
            mapSearchDateParameter(requestQueryParameters, hamburgSudQueryParameters);
            mapDateQualifierParameter(requestQueryParameters, hamburgSudQueryParameters);
            mapEquipmentSize(requestQueryParameters, hamburgSudQueryParameters);
            mapEquipmentType(hamburgSudQueryParameters);
            mapCargoType(hamburgSudQueryParameters);
            setLimit(hamburgSudQueryParameters);
            setDirectOnly(requestQueryParameters, hamburgSudQueryParameters);
            String scacCode = serviceDiscoveryConfig.getScacCodeMapping().get(serviceDiscoveryConfig.getOwner());
            setScacCode(scacCode, hamburgSudQueryParameters);
            serviceDiscoveryConfigs.addAll(buildServiceDiscoveryConfigPortPermutations(originDestinationPermutations, serviceDiscoveryConfig, hamburgSudQueryParameters));
        }
        return serviceDiscoveryConfigs;
    }

    private void mapSearchDateParameter(Map<String, Object> requestQueryParameters, Map<String, Object> hamburgSudQueryParameters) {
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute())) {
            String searchDate = requestQueryParameters.get(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute()).toString();
            hamburgSudQueryParameters.put(HamburgSudQueryParameters.SEARCH_DATE.getParam(), searchDate);
        }
    }
    
    private void mapDateQualifierParameter(Map<String, Object> requestQueryParameters, Map<String, Object> hamburgSudQueryParameters) {
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute())) {
            String searchDateType = requestQueryParameters.get(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute()).toString();
            if(SearchDateType.ByArrivalDate.name().equalsIgnoreCase(searchDateType)) {
                hamburgSudQueryParameters.put(HamburgSudQueryParameters.DATE_QUALIFIER.getParam(), DateQualifier.latestArrival);
            } else if(SearchDateType.ByDepartureDate.name().equalsIgnoreCase(searchDateType)) {
                hamburgSudQueryParameters.put(HamburgSudQueryParameters.DATE_QUALIFIER.getParam(), DateQualifier.earliestDeparture);
            }
        }
    }
    
    private void mapEquipmentSize(Map<String, Object> requestQueryParameters, Map<String, Object> hamburgSudQueryParameters) {
        //valus are 20 and 40 if requested, by default all sizes will be searched, hence, do nothing and return
    }
    
    private void mapEquipmentType(Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.EQUIPMENT_TYPE.getParam(), GENERAL_PURPOSE_EQUIPMENT_TYPE);
    }
    
    private void mapCargoType(Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.CARGO_TYPE.getParam(), GENERAL_CARGO_TYPE);
    }
    
    
    private void setLimit(Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.LIMIT.getParam(), 20);
    }
    
    private void setDirectOnly(Map<String, Object> requestQueryParameters, Map<String, Object> hamburgSudQueryParameters) {
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchOptionalCriteria.DIRECT_ONLY.getAttribute())) {
            Boolean directOnly = Boolean.parseBoolean(requestQueryParameters.get(ScheduleSearchOptionalCriteria.DIRECT_ONLY.getAttribute()).toString());
            hamburgSudQueryParameters.put(HamburgSudQueryParameters.DIRECT_ONLY.getParam(), directOnly);
        }
    }
    
    private void setScacCode(String scacCode, Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.SCAC.getParam(), scacCode);
    }
    
    /**
     * builds multiple ServiceDiscoveryConfig objects based on permutations, if any, to support nearby origin and destination ports
     * @param originDestinationPermutations
     * @param serviceDiscoveryConfig
     * @param hamburgSudQueryParameters
     * @return 
     */
    private List<ServiceDiscoveryConfig> buildServiceDiscoveryConfigPortPermutations(Multimap<String, String> originDestinationPermutations, ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> hamburgSudQueryParameters) {
        List<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new ArrayList<>();
        if(null != originDestinationPermutations && null != hamburgSudQueryParameters) {
            originDestinationPermutations.keySet().stream().forEach((String origin) -> {
                ServiceDiscoveryConfig serviceDiscoveryConfigClone = SerializationUtils.clone(serviceDiscoveryConfig);
                Map<String, Object> clonedHamburgSudQueryParameters = SerializationUtils.clone((HashMap) hamburgSudQueryParameters);
                Collection<String> destinationValues = originDestinationPermutations.get(origin);
                destinationValues.stream().forEach((String destination) -> {
                    setFromParameter(origin, clonedHamburgSudQueryParameters);
                    setToParameter(destination, clonedHamburgSudQueryParameters);
                    serviceDiscoveryConfigClone.setQueryParams(clonedHamburgSudQueryParameters);
                    serviceDiscoveryConfigs.add(serviceDiscoveryConfigClone);
                });
                    
            });
        }
        return serviceDiscoveryConfigs;
    }
    
    private void setFromParameter(String fromUnlocCode, Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.FROM.getParam(), fromUnlocCode.toLowerCase());
    }
    
    private void setToParameter(String toUnlocCode, Map<String, Object> hamburgSudQueryParameters) {
        hamburgSudQueryParameters.put(HamburgSudQueryParameters.TO.getParam(), toUnlocCode.toLowerCase());
    }
}
