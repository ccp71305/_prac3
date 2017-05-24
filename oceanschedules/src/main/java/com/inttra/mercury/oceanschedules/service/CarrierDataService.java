package com.inttra.mercury.oceanschedules.service;

import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.AbstractOSRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.util.ScheduleSearchHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.ws.rs.client.Client;

/**
 * this class calls and manages carrier data retrieved from network-participant
 *
 */
public class CarrierDataService extends AbstractOSRestExchangeService {

    private static final String ID = "id";
    private static final String GLOBAL_ID = "globalId";
    private static final String NAME = "name";
    private static final String IDENTIFIER = "identifier";
    private static final String IDENTIFIER_TYPE = "type";
    private static final String VALUE = "value";
    private static final String INTTRA_COMPANY_ID_TYPE = "inttraCompanyId";
    private static final String CARRIER_ID_TYPE = "carrierId";
    private static final String SCAC_CODE_TYPE = "scacCode";

    @Inject
    public CarrierDataService(Client client, ServiceLocator serviceLocator) {
        this.client = client;
        this.serviceLocator = serviceLocator;
    }

    public List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
        ServiceDiscoveryConfig inttraCarrierDataResourceConfig = serviceLocator.getCarrierDataResource();
        if (inttraCarrierDataResourceConfig == null) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_CARRIER_DATA_RESOURCE_NOT_DEFINED);
        }
        List<Map> carrierDataMap = doPerformRestRequest(inttraCarrierDataResourceConfig, Map.class);
        List<CarrierData> carrierData = buildCarrierData(carrierDataMap);
        if (null != carrierData && !carrierData.isEmpty()) {
            return carrierData.stream().filter((CarrierData data) -> requestedScacCodes.contains(data.getScacCode())).collect(Collectors.toList());
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }
    }

    private List<CarrierData> buildCarrierData(List<Map> carrierDataMap) {
        if (carrierDataMap == null) {
            return null;
        }
        List<CarrierData> carrierDataList = new ArrayList<>();
        carrierDataMap.stream()
                .forEach((Map carrierMap) -> {
                    CarrierData carrierData = mapCarrierData(carrierMap);
                    if (null != carrierData) {
                        carrierDataList.add(carrierData);
                    }
                });
        return carrierDataList;
    }

    private CarrierData mapCarrierData(Map carrierMap) {
        if (carrierMap == null) {
            return null;
        }
        CarrierData carrierData = new CarrierData();
        if (mapContainsKey(carrierMap, ID)) {
            carrierData.setId(Integer.parseInt(carrierMap.get(ID).toString()));
        }
        if (mapContainsKey(carrierMap, GLOBAL_ID)) {
            carrierData.setGlobalId(carrierMap.get(GLOBAL_ID).toString());
        }
        if (mapContainsKey(carrierMap, NAME)) {
            carrierData.setCompanyName(carrierMap.get(NAME).toString());
        }
        List<Map> identifier = (ArrayList) carrierMap.get(IDENTIFIER);
        if (null != identifier && !identifier.isEmpty()) {
            identifier.stream()
                    .forEach((Map identifierMap) -> {
                        if (INTTRA_COMPANY_ID_TYPE.equals(identifierMap.get(IDENTIFIER_TYPE)) && mapContainsKey(identifierMap, VALUE)) {
                            carrierData.setInttraCompanyId(identifierMap.get(VALUE).toString());
                        } else if (CARRIER_ID_TYPE.equals(identifierMap.get(IDENTIFIER_TYPE)) && mapContainsKey(identifierMap, VALUE)) {
                            carrierData.setCarrierId(identifierMap.get(VALUE).toString());
                        } else if (SCAC_CODE_TYPE.equals(identifierMap.get(IDENTIFIER_TYPE)) && mapContainsKey(identifierMap, VALUE)) {
                            carrierData.setScacCode(identifierMap.get(VALUE).toString());
                        }
                    });
        }
        return carrierData;
    }

    public void addUnsubscribedCarrierApis(List<CarrierData> carrierData, final Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
        if (null != carrierData && !carrierData.isEmpty() && null != apiServices) {
            List<String> carrierIds = new ArrayList<>();
            carrierData.stream()
                    .forEach((CarrierData cData) -> {
                        carrierIds.add(cData.getCompanyName());
                    });
            ServiceDiscoveryConfig configuredFallbackScheduleDataResource = buildFallbackScheduleDataResource(carrierIds, resolvedQueryParams);
            apiServices.add(configuredFallbackScheduleDataResource);
        }
    }

    public void addSubscribedCarrierApis(List<CarrierData> carrierData, final Map<String, String> resolvedQueryParams, List<ServiceDiscoveryConfig> apiServices) {
        List<ServiceDiscoveryConfig> services = new ArrayList<>();
        if (null != carrierData && !carrierData.isEmpty() && null != apiServices) {
            Map<String, ServiceDiscoveryConfig> subscribedCarrierResourcesMap = serviceLocator.buildSubscribedCarrierResourceMap();
            carrierData.stream().parallel()
                    .forEach((CarrierData cData) -> {
                        ServiceDiscoveryConfig subscribedCarrierResource = subscribedCarrierResourcesMap.get(cData.getScacCode());
                        if (null != subscribedCarrierResource) {
                            subscribedCarrierResource.setQueryParams(resolvedQueryParams);
                            services.add(subscribedCarrierResource);
                            carrierData.remove(cData);
                        }
                    });
            apiServices.addAll(services);
        }
    }

    public ServiceDiscoveryConfig buildFallbackScheduleDataResource(List<String> carrierIds, Map<String, String> queryParams) {
        ServiceDiscoveryConfig inttraFallbackResource = serviceLocator.getInttraScheduleResource();
        if (null == inttraFallbackResource) {
            return null;
        } else {
            ServiceDiscoveryConfig unsubscribedFallbackResource = new ServiceDiscoveryConfig();
            unsubscribedFallbackResource.setType(inttraFallbackResource.getType());
            unsubscribedFallbackResource.setOwner(inttraFallbackResource.getOwner());
            unsubscribedFallbackResource.setBaseUri(inttraFallbackResource.getBaseUri());
            unsubscribedFallbackResource.setDomain(inttraFallbackResource.getDomain());
            unsubscribedFallbackResource.setMethod(inttraFallbackResource.getMethod());
            unsubscribedFallbackResource.setPath(inttraFallbackResource.getPath());
            unsubscribedFallbackResource.setPort(inttraFallbackResource.getPort());
            unsubscribedFallbackResource.setProtocol(inttraFallbackResource.getProtocol());
            unsubscribedFallbackResource.setPayload(ScheduleSearchHelper.buildInternalScheduleSearchPayload(carrierIds, queryParams));
            return unsubscribedFallbackResource;
        }
    }
    
    private boolean mapContainsKey(Map map, String key) {
        if(null != map) {
            if(null != map.get(key)) {
                return true;
            }
        }
        return false;
    }
}
