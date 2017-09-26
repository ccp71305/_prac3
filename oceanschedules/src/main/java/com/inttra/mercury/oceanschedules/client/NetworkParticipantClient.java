package com.inttra.mercury.oceanschedules.client;

import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.util.CarrierDataField;
import com.inttra.mercury.oceanschedules.util.function.FunctionUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * this class calls and manages carrier data retrieved from network-participant
 *
 */
public class NetworkParticipantClient {

    public final static String NETWORK_FUNCTION_CODE = "networkFunctionCode";
    private final OceanSchedulesRestExchangeService restExchangeService;
    private final ServiceLocator serviceLocator;

    @Inject
    public NetworkParticipantClient(OceanSchedulesRestExchangeService restExchangeService, ServiceLocator serviceLocator) {
        this.restExchangeService = restExchangeService;
        this.serviceLocator = serviceLocator;
    }


    /**
     * This method lists all carriers provided by
     * the corresponding NetworkParticipant api
     * NOTE: In the future, this list should be limited to carriers
     * providing OS schedules data (either by API or EDI)
     *
     * @return
     */
    public List<CarrierData> getAllCarrierData() {
        ServiceDiscoveryConfig inttraCarrierDataResourceConfig = serviceLocator.getCarrierDataResource();
        if (inttraCarrierDataResourceConfig == null) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_CARRIER_DATA_RESOURCE_NOT_DEFINED);
        }
        if (inttraCarrierDataResourceConfig.getQueryParams() == null ) {
            inttraCarrierDataResourceConfig.setQueryParams(new HashMap<String,Object>());
        }
        List<CarrierData> carrierData = new ArrayList<>();
        for (CarrierNetworkFunctionCode carrierNetworkFunctionCode: CarrierNetworkFunctionCode.values() ) {
            inttraCarrierDataResourceConfig.getQueryParams().put(NETWORK_FUNCTION_CODE, carrierNetworkFunctionCode.getAttribute());
            List<Map> carrierDataMap = restExchangeService.exchange(inttraCarrierDataResourceConfig, Map.class);
            carrierData.addAll( buildCarrierData(carrierDataMap) );
        }

        if (null != carrierData && !carrierData.isEmpty()) {
            return carrierData;
        } else {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }
    }

    /**
     * This method takes list of scac codes and exchanges a rest request with
     * the corresponding NetworkParticipant api in order to return CarrierData
     * associated with the scac codes
     *
     * @param requestedScacCodes
     * @return
     */
    public List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
        if (null == requestedScacCodes) {
            return Collections.emptyList();
        }
        ServiceDiscoveryConfig inttraCarrierDataResourceConfig = serviceLocator.getCarrierDataResource();
        if (inttraCarrierDataResourceConfig == null) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.INTTRA_CARRIER_DATA_RESOURCE_NOT_DEFINED);
        }
        List<Map> carrierDataMap = restExchangeService.exchange(inttraCarrierDataResourceConfig, Map.class);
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
        if (FunctionUtils.mapContainsKey(carrierMap, CarrierDataField.ID.getField())) {
            carrierData.setId(Integer.parseInt(carrierMap.get(CarrierDataField.ID.getField()).toString()));
        }
        if (FunctionUtils.mapContainsKey(carrierMap, CarrierDataField.GLOBAL_ID.getField())) {
            carrierData.setGlobalId(carrierMap.get(CarrierDataField.GLOBAL_ID.getField()).toString());
        }
        if (FunctionUtils.mapContainsKey(carrierMap, CarrierDataField.NAME.getField())) {
            carrierData.setCarrierName(carrierMap.get(CarrierDataField.NAME.getField()).toString());
        }
        List<Map> identifier = (ArrayList) carrierMap.get(CarrierDataField.IDENTIFIER.getField());
        if (null != identifier && !identifier.isEmpty()) {
            identifier.stream()
                    .forEach((Map identifierMap) -> {
                        if (CarrierDataField.INTTRA_COMPANY_ID_TYPE.getField().equals(identifierMap.get(CarrierDataField.IDENTIFIER_TYPE.getField()))
                                && FunctionUtils.mapContainsKey(identifierMap, CarrierDataField.VALUE.getField())) {
                            carrierData.setInttraCompanyId(identifierMap.get(CarrierDataField.VALUE.getField()).toString());
                        } else if (CarrierDataField.CARRIER_ID_TYPE.getField().equals(identifierMap.get(CarrierDataField.IDENTIFIER_TYPE.getField()))
                                && FunctionUtils.mapContainsKey(identifierMap, CarrierDataField.VALUE.getField())) {
                            carrierData.setCarrierId(identifierMap.get(CarrierDataField.VALUE.getField()).toString());
                        } else if (CarrierDataField.SCAC_CODE_TYPE.getField().equals(identifierMap.get(CarrierDataField.IDENTIFIER_TYPE.getField()))
                                && FunctionUtils.mapContainsKey(identifierMap, CarrierDataField.VALUE.getField())) {
                            carrierData.setScacCode(identifierMap.get(CarrierDataField.VALUE.getField()).toString());
                        }
                    });
        }
        return carrierData;
    }
}
