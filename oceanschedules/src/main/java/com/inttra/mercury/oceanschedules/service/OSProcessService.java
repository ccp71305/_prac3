package com.inttra.mercury.oceanschedules.service;

import com.google.inject.Inject;
import com.inttra.mercury.oceanschedules.client.NetworkParticipantClient;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.IntegrationProfileClient;
import com.inttra.mercury.oceanschedules.client.inttraNetworkServices.IntegrationProfileFormatClient;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfile;
import com.inttra.mercury.oceanschedules.domain.inttraNetworkServices.IntegrationProfileFormat;
import com.inttra.mercury.oceanschedules.exception.MercuryOSServiceException;
import com.inttra.mercury.oceanschedules.rto.CarrierData;
import lombok.extern.slf4j.Slf4j;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
public class OSProcessService {

    private final NetworkParticipantClient networkParticipantClient;
    private final IntegrationProfileClient integrationProfileClient;
    private final IntegrationProfileFormatClient integrationProfileFormatClient;

    @Inject
    public OSProcessService(NetworkParticipantClient networkParticipantClient,
                            IntegrationProfileClient integrationProfileClient,
                            IntegrationProfileFormatClient integrationProfileFormatClient) {

        this.networkParticipantClient = networkParticipantClient;
        this.integrationProfileClient = integrationProfileClient;
        this.integrationProfileFormatClient = integrationProfileFormatClient;
    }

    public List<String> getOSInboundCarrierScacs() {
        List<CarrierData> carrierDataList = networkParticipantClient.getAllCarrierData();
        if (carrierDataList == null) {
            throw new MercuryOSServiceException(
                    MercuryOSServiceException.MER_OSSVC_EX.NO_CARRIER_DATA_FOUND);
        }
        Set<Integer> integrationProfiles = getIntegrationProfileFromIntegrationProfileFormat();
        return carrierDataList.stream()
                .map((CarrierData carrier) -> {
                    IntegrationProfile integrationProfile = integrationProfileClient.getIntegrationProfileByNetworkParticipant(carrier.getId());
                    if (integrationProfile != null && integrationProfiles.contains(integrationProfile.getIntegrationProfileId())) {
                        return carrier.getScacCode();
                    }
                    return null;
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    private Set<Integer> getIntegrationProfileFromIntegrationProfileFormat() {
        List<IntegrationProfileFormat> integrationProfileFormats = integrationProfileFormatClient.getOSInboundIntegrationProfileFormatList();
        Set<Integer> integrationProfiles = new HashSet<>();
        integrationProfileFormats.forEach(integrationProfileFormat -> integrationProfiles.add(integrationProfileFormat.getIntegrationProfileId()));
        return integrationProfiles;
    }

}
