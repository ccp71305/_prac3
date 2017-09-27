package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Singleton
public class ForecastExternalDataReceiver {

    private final GeographyClient geographyClient;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ContractService contractService;

    @Inject
    public ForecastExternalDataReceiver(final GeographyClient geographyClient,
                                        final NetworkParticipantServiceClient networkParticipantServiceClient,
                                        final ContractService contractService) {
        this.geographyClient = geographyClient;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.contractService = contractService;
    }

    public ForecastExternalData getForecastExternalData(final ForecastDetails forecastDetails,
                                                        final int inttraCompanyId) throws NetworkParticipantNotFoundException {
        final int polLocationId = forecastDetails.getPortOfLoad().getLocationId();
        final int podLocationId = forecastDetails.getPortOfDischarge().getLocationId();
        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        final int customerParticipantId = forecastDetails.getCustomerParticipantId();

        return ForecastExternalData.builder()
                .globalParticipantId(globalParticipantId)
                .customer(networkParticipantServiceClient.getNetworkParticipantById(customerParticipantId).orElse(null))
                .portOfLoad(geographyClient.getLocationById(polLocationId).orElse(null))
                .portOfDischarge(geographyClient.getLocationById(podLocationId).orElse(null))
                .contracts(getContractsMap(forecastDetails))
                .build();
    }

    private Map<String, Contract> getContractsMap(final ForecastDetails forecastDetails) {
        final List<AllocationPreference> allocationPreferences = forecastDetails.getAllocationPreferences();
        final List<String> contractIds = allocationPreferences.stream()
                .map(AllocationPreference::getContractId)
                .collect(Collectors.toList());
        final List<Contract> contracts = contractService.getContractsByIds(contractIds);
        return contracts.stream().collect(Collectors.toMap(
                Contract::getUniqueId,
                Function.identity()));
    }
}
