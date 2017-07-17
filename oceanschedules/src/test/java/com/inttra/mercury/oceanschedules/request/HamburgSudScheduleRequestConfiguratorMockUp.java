package com.inttra.mercury.oceanschedules.request;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.inttra.mercury.MockUpBase;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.rto.SearchDateType;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchRequiredCriteria;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiFunction;
import mockit.Mock;
import mockit.MockUp;

/**
 * handles initialization of mock ups for the
 * HamburgSudScheduleRequestConfiguratorTest class
 *
 */
public class HamburgSudScheduleRequestConfiguratorMockUp extends MockUpBase {

    public void initializeApplySuccessMockUp() {
        new MockUp<HamburgSudScheduleRequestConfigurator>() {
            @Mock
            Set<String> extractOriginUnlocCodes(Map<String, Object> requestQueryParameters) {
                return getTestOriginSingleUnlocCodeList();
            }
            @Mock
            Set<String> extractDestinationUnlocCodes(Map<String, Object> requestQueryParameters) {
                return getTestDestinationSingleUnlocCodeList();
            }
            @Mock
            Set<ServiceDiscoveryConfig> mapAllQueryParameters(Multimap<String, String> originDestinationPermutations, ServiceDiscoveryConfig serviceDiscoveryConfig, Map<String, Object> requestQueryParameters) {
                return getMappedQueryParams();
            }
        };
        new MockUp<FunctionUtils>() {
            BiFunction<List<String>, List<String>, Multimap<String, String>> calculatePermutations() {
                return (List<String> origins, List<String> destinations) -> {
                    return getPermutationList();
                };
            }
        };
    }
    
    public void initializeExtractUnlocCodesSuccessMockUp() {
        new MockUp<HamburgSudScheduleRequestConfigurator>() {
            @Mock
            Set<String> extractUnlocCodes(Map<String, Object> requestQueryParameters, ScheduleSearchRequiredCriteria scheduleSearchRequiredCriteria) {
                return getTestOriginSingleUnlocCodeList();
            }
        };
    }

    private Set<String> getTestOriginSingleUnlocCodeList() {
        Set<String> singleOriginList = new HashSet<>();
        singleOriginList.add("USEWR");
        return singleOriginList;
    }
    
    private Set<String> getTestDestinationSingleUnlocCodeList() {
        Set<String> singleDestinationList = new HashSet<>();
        singleDestinationList.add("INNSA");
        return singleDestinationList;
    }
    
    private Set<String> getTestOriginMultiUnlocCodeList() {
        Set<String> multiOriginList = new HashSet<>();
        multiOriginList.add("USEWR");
        multiOriginList.add("USUYU");
        multiOriginList.add("USPEB");
        return multiOriginList;
    }
    
    private Set<String> getTestDestinationMultiUnlocCodeList() {
        Set<String> multiDestinationList = new HashSet<>();
        multiDestinationList.add("INNSA");
        multiDestinationList.add("INBOM");
        multiDestinationList.add("INNMB");
        return multiDestinationList;
    }
    
    private Multimap<String, String> getPermutationList() {
        Multimap<String, String> permutations = HashMultimap.create();
        permutations.put("USEWR", "INNSA");
        permutations.put("USEWR", "INNMB");
        permutations.put("USUYU", "INNSA");
        permutations.put("USUYU", "INNMB");
        return permutations;
    }
    
    private Set<ServiceDiscoveryConfig> getMappedQueryParams() {
        Set<ServiceDiscoveryConfig> serviceDiscoveryConfigs = new HashSet<>();
        ServiceDiscoveryConfig serviceDiscoveryConfig = new ServiceDiscoveryConfig();
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put("from", "USEWR");
        queryParams.put("to", "INNSA");
        serviceDiscoveryConfig.setQueryParams(queryParams);
        serviceDiscoveryConfigs.add(serviceDiscoveryConfig);
        return serviceDiscoveryConfigs;
    }
    
    public Map<String, Object> getAllRequiredRequestParameters() {
        Map<String, Object> queryParams = new HashMap<>();
        queryParams.put(ScheduleSearchRequiredCriteria.SCACS.getAttribute(), "sudu");
        queryParams.put(ScheduleSearchRequiredCriteria.ORIGIN_PORT.getAttribute(), "USEWR");
        queryParams.put(ScheduleSearchRequiredCriteria.DESTINATION_PORT.getAttribute(), "INNSA");
        queryParams.put(ScheduleSearchRequiredCriteria.SEARCH_DATE.getAttribute(), "2017-07-07");
        queryParams.put(ScheduleSearchRequiredCriteria.SEARCH_DATE_TYPE.getAttribute(), SearchDateType.ByArrivalDate);
        queryParams.put(ScheduleSearchRequiredCriteria.WEEKS_OUT.getAttribute(), 6);
        return queryParams;
    }
}
