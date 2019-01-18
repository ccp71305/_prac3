package com.inttra.mercury.oceanschedules.client;

import com.google.common.base.Strings;
import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.NetworkParticipantServiceImpl;
import com.inttra.mercury.oceanschedules.config.ServiceDiscoveryConfig;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.Identifier;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.NetworkParticipant;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.restclient.OceanSchedulesRestExchangeService;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.service.locator.ServiceLocator;
import com.inttra.mercury.oceanschedules.util.CarrierDataField;

import static com.inttra.mercury.oceanschedules.util.function.FunctionUtils.mapContainsKey;

import java.util.*;
import java.util.stream.Collectors;

/**
 * this class calls and manages carrier data retrieved from network-participant
 */
public class NetworkParticipantClient {

    public final static String NETWORK_FUNCTION_CODE = "networkFunctionCode";
    private final OceanSchedulesRestExchangeService restExchangeService;
    private final ServiceLocator serviceLocator;
    private NetworkParticipantServiceImpl networkParticipantServiceImpl;

    @Inject
    public NetworkParticipantClient(OceanSchedulesRestExchangeService restExchangeService,
                                    ServiceLocator serviceLocator,
                                    NetworkParticipantServiceImpl networkParticipantServiceImpl) {
        this.restExchangeService = restExchangeService;
        this.serviceLocator = serviceLocator;
        this.networkParticipantServiceImpl = networkParticipantServiceImpl;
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
        List<CarrierData> carrierData = new ArrayList<>();
        for (CarrierNetworkFunctionCode carrierNetworkFunctionCode : CarrierNetworkFunctionCode.
                values()) {
            Optional<List<NetworkParticipant>> networkParticipants = networkParticipantServiceImpl.getByNetworkFunctionCode(carrierNetworkFunctionCode.getAttribute());
            if (networkParticipants.isPresent()) {
                List<NetworkParticipant> networkParticipantList = networkParticipants.get();
                carrierData.addAll(buildCarrierData(networkParticipantList));
            }
        }

        if (null != carrierData && !carrierData.isEmpty()) {
            return carrierData;
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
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
        List<CarrierData> carrierData = getAllCarrierData();
        if (null != carrierData && !carrierData.isEmpty()) {
            return carrierData.stream().filter((CarrierData data) -> requestedScacCodes.contains(
                    data.getScacCode())).collect(Collectors.toList());
        } else {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }
    }

    private List<CarrierData> buildCarrierData(List<NetworkParticipant> networkParticipants) {
        if (networkParticipants == null) {
            return null;
        }
        List<CarrierData> carrierDataList = new ArrayList<>();
        networkParticipants.stream()
                .forEach((NetworkParticipant networkParticipant) -> {
                    CarrierData carrierData = mapCarrierData(networkParticipant);
                    if (null != carrierData) {
                        carrierDataList.add(carrierData);
                    }
                });
        return carrierDataList;
    }

    private CarrierData mapCarrierData(NetworkParticipant networkParticipant) {
        if (networkParticipant == null) {
            return null;
        }
        CarrierData carrierData = new CarrierData();
        carrierData.setId(networkParticipant.getId());
        if (!Strings.isNullOrEmpty(networkParticipant.getGlobalId())) {
            carrierData.setGlobalId(networkParticipant.getGlobalId());
        }
        if (!Strings.isNullOrEmpty(networkParticipant.getName())) {
            carrierData.setCarrierName(networkParticipant.getName());
        }
        List<Identifier> identifiers = networkParticipant.getIdentifier();
        if (null != identifiers && !identifiers.isEmpty()) {
            identifiers.stream()
                    .forEach((Identifier identifier) -> {
                        if (CarrierDataField.INTTRA_COMPANY_ID_TYPE.getField().equalsIgnoreCase(identifier.getType())) {
                            carrierData.setInttraCompanyId(identifier.getValue());
                        } else if (CarrierDataField.CARRIER_ID_TYPE.getField().equalsIgnoreCase(identifier.getType())) {
                            carrierData.setCarrierId(identifier.getValue());
                        } else if (CarrierDataField.SCAC_CODE_TYPE.getField().equalsIgnoreCase(identifier.getType())) {
                            carrierData.setScacCode(identifier.getValue());
                        }
                    });
        }
        return carrierData;
    }
}
