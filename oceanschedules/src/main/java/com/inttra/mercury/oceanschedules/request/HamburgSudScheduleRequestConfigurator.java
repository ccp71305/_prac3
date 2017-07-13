package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchOptionalCriteria;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.Map;

/**
 * Consumes a Hamburg Sud ServiceDiscoveryConfig for schedule data and applies
 * the necessary mapping configuration from Inttra schedule request parameters
 * to Hamburg Sud api specific requirements
 *
 */
public class HamburgSudScheduleRequestConfigurator implements ApiRequestConfiguratorFunction {

    private static final String GENERAL_PURPOSE_EQUIPMENT_TYPE = "GeneralPurpose";
    private static final String GENERAL_CARGO_TYPE = "General";
    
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
    public void accept(ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> requestQueryParameters) {
        Map<String, Object> hamburgSudQueryParameters = serviceDiscoveryConfig.getQueryParams();
        mapFromParameter(requestQueryParameters, hamburgSudQueryParameters);
        mapToParameter(requestQueryParameters, hamburgSudQueryParameters);
        mapSearchDateParameter(requestQueryParameters, hamburgSudQueryParameters);
        mapDateQualifierParameter(requestQueryParameters, hamburgSudQueryParameters);
        mapEquipmentSize(requestQueryParameters, hamburgSudQueryParameters);
        mapEquipmentType(hamburgSudQueryParameters);
        mapCargoType(hamburgSudQueryParameters);
        setLimit(hamburgSudQueryParameters);
        setDirectOnly(requestQueryParameters, hamburgSudQueryParameters);
        String scacCode = serviceDiscoveryConfig.getScacCodeMapping().get(serviceDiscoveryConfig.getOwner());
        setScacCode(scacCode, hamburgSudQueryParameters);
        serviceDiscoveryConfig.setQueryParams(hamburgSudQueryParameters);
    }

    //TODO::origin port may contains multiple ports if nearby ports are requested
    private void mapFromParameter(Map<String, Object> requestQueryParameters, Map<String, Object> hamburgSudQueryParameters) {
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute())) {
            String originUnlocCodes = requestQueryParameters.get(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute()).toString();
            hamburgSudQueryParameters.put(HamburgSudQueryParameters.FROM.getParam(), originUnlocCodes);
        }
    }

    //TODO::destination port may contains multiple ports if nearby ports are requested
    private void mapToParameter(Map<String, Object> requestQueryParameters, Map<String, Object> hamburgSudQueryParameters) {
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute())) {
            String destinationUnlocCodes = requestQueryParameters.get(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute()).toString();
            hamburgSudQueryParameters.put(HamburgSudQueryParameters.TO.getParam(), destinationUnlocCodes);
        }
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
}
