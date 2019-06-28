package com.inttra.mercury.oceanschedules.client.networkservices.participant;

import com.google.common.base.Strings;
import com.google.common.cache.CacheLoader;
import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import com.inttra.mercury.config.ServiceDefinition;
import com.inttra.mercury.oceanschedules.client.networkservices.NetworkServiceClient;
import com.inttra.mercury.oceanschedules.client.networkservices.ServiceCache;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.CarrierNetworkFunctionCode;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.Identifier;
import com.inttra.mercury.oceanschedules.client.networkservices.participant.model.NetworkParticipant;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import com.inttra.mercury.oceanschedules.util.CarrierDataField;
import lombok.extern.slf4j.Slf4j;

import javax.ws.rs.core.GenericType;
import javax.ws.rs.core.MultivaluedHashMap;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * this class calls and manages carrier data retrieved from Participant Service
 */
@Singleton
@Slf4j
public class NetworkParticipantClient {

    private static final String PARTICIPANT_SERVICE_KEY = "participants";
    private static final String NETWORK_FUNCTION_CODE = "networkFunctionCode";
    private static final GenericType<List<NetworkParticipant>> PARTICIPANT_LIST_TYPE = new GenericType<List<NetworkParticipant>>() {};
    private final ServiceDefinition participantServiceDefinition;
    private final NetworkServiceClient networkServiceClient;
    private final ServiceCache<String, List<CarrierData>> carrierDatasByFunctionCode;

    @Inject
    public NetworkParticipantClient(@Named(PARTICIPANT_SERVICE_KEY) final ServiceDefinition participantServiceDefinition,
                                    final NetworkServiceClient networkServiceClient) {
        this.participantServiceDefinition = participantServiceDefinition;
        this.networkServiceClient = networkServiceClient;
        this.carrierDatasByFunctionCode = new ServiceCache<>(createCacheLoaderForCarrierDataByFunctionCode());
    }

    /**
     * This method lists all carriers provided by
     * the corresponding Participant api
     *
     * @return List of CarrierData objects representing all carriers (VO and NVO)
     */
    public List<CarrierData> getAllCarrierData() {
        List<CarrierData> carrierData = new ArrayList<>();
        for (CarrierNetworkFunctionCode carrierNetworkFunctionCode : CarrierNetworkFunctionCode.values()) {
            carrierData.addAll(getByNetworkFunctionCode(carrierNetworkFunctionCode.getAttribute()));
        }
        if (carrierData.isEmpty()) {
            throw new MercuryOSServiceException(MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }
        return carrierData;
    }

    /**
     * Gets all carriers from Participant API
     * Collects CarreirData objects with matching scac codes from the requestedScacCodes listt
     * @param requestedScacCodes List of scac codes that should be retained
     * @return List of CarrierData objects with a scac code matching one of the request scac codes.
     */
    public List<CarrierData> getCarrierDataByScacs(List<String> requestedScacCodes) {
        if (requestedScacCodes == null) {
            return Collections.emptyList();
        }
        List<CarrierData> carrierDataList = getAllCarrierData();
        return carrierDataList
                .stream()
                .filter((CarrierData carrierData) -> requestedScacCodes.contains(carrierData.getScacCode()))
                .collect(Collectors.toList());
    }

    /**
     * Get list of cached CarrierData objects for the request network function code
     * Or gets participants from Participant API and converts list to CarrierData
     * @param networkFunctionCode VO or NVO function code
     * @return List of participants matching search criteria or empty list
     */
    private List<CarrierData> getByNetworkFunctionCode(String networkFunctionCode) {
        // if absent then trigger cache loader to load from network service
        return carrierDatasByFunctionCode.getValue(networkFunctionCode);
    }

    /**
     * Get list of participants from Participant API and converts to CarrierData List
     */
    private CacheLoader<String, List<CarrierData>> createCacheLoaderForCarrierDataByFunctionCode() {
        return new CacheLoader<String, List<CarrierData>>() {
            @Override
            public List<CarrierData> load(final String networkFunctionCode) throws Exception {
                final MultivaluedHashMap<String, Object> params = new MultivaluedHashMap<>();
                params.add(NETWORK_FUNCTION_CODE, networkFunctionCode);
                final List<NetworkParticipant> participants = networkServiceClient.get(
                        participantServiceDefinition.getUri(),
                        params,
                        PARTICIPANT_LIST_TYPE);
                if (participants == null || participants.isEmpty()) {
                    return Collections.emptyList();
                }
                return participants.stream()
                        .filter(Objects::nonNull)
                        .map(networkParticipant -> mapCarrierData(networkParticipant))
                        .collect(Collectors.toList());
            }
        };
    }

    private CarrierData mapCarrierData(NetworkParticipant networkParticipant) {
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
            identifiers.forEach((Identifier identifier) -> {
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
