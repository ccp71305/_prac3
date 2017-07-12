package com.inttra.mercury.oceanschedules.request;

import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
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

    @Override
    public void accept(ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> requestQueryParameters) {
        Map<String, Object> hamburgSudQueryParameters = serviceDiscoveryConfig.getQueryParams();
        mapFromParameter(requestQueryParameters, hamburgSudQueryParameters);
        mapToParameter(requestQueryParameters, hamburgSudQueryParameters);
        serviceDiscoveryConfig.setQueryParams(hamburgSudQueryParameters);
    }

    private void mapFromParameter(Map<String, Object> requestQueryParameters, Map<String, Object> hamburgSudQueryParameters) {
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute())) {
            String originUnlocCodes = requestQueryParameters.get(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute()).toString();
            hamburgSudQueryParameters.put(HamburgSudQueryParameters.FROM.getParam(), originUnlocCodes);
        }
    }

    private void mapToParameter(Map<String, Object> requestQueryParameters, Map<String, Object> hamburgSudQueryParameters) {
        if (FunctionUtils.mapContainsKey(requestQueryParameters, ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute())) {
            String destinationUnlocCodes = requestQueryParameters.get(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute()).toString();
            hamburgSudQueryParameters.put(HamburgSudQueryParameters.FROM.getParam(), destinationUnlocCodes);
        }
    }
}
