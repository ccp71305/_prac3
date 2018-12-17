package com.inttra.mercury.cam.forecast.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractByIdFinder;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.Geography;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.ContainerTypeServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.customer.service.CustomerByKeysLoader;
import com.inttra.mercury.cam.forecast.model.AllocationPreference;
import com.inttra.mercury.cam.forecast.model.ForecastDetails;
import com.inttra.mercury.cam.forecast.model.ForecastExternalData;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Singleton
public class ForecastExternalDataReceiver {

    static final String CONNECTION_CARRIER_TYPE = "carrier";
    private final GeographyClient geographyClient;
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final ContractByIdFinder contractService;
    private final ContainerTypeServiceClient containerTypeService;
    private final CustomerByKeysLoader customerByKeysLoader;

    @Inject
    public ForecastExternalDataReceiver(final GeographyClient geographyClient,
                                        final NetworkParticipantServiceClient networkParticipantServiceClient,
                                        final ContractByIdFinder contractService, ContainerTypeServiceClient containerTypeService,
                                        CustomerByKeysLoader customerByKeysLoader) {
        this.geographyClient = geographyClient;
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.contractService = contractService;
        this.containerTypeService = containerTypeService;
        this.customerByKeysLoader = customerByKeysLoader;
    }

    public ForecastExternalData getForecastExternalData(TenantContext tenantContext, ForecastDetails forecastDetails) throws NetworkParticipantNotFoundException {
        final int globalParticipantId = tenantContext.getGlobalParticipantId();
        Optional<Geography> portOfLoadGeography = getPortGeography(forecastDetails.getPortOfLoad());
        Optional<Geography> portOfDischargeGeography = getPortGeography(forecastDetails.getPortOfDischarge());
        final String customerKey = forecastDetails.getCustomerKey();
        final String containerType = forecastDetails.getContainerType();

        return ForecastExternalData.builder()
                .globalParticipantId(globalParticipantId)
                .customer(customerByKeysLoader.getByKey(tenantContext, customerKey).orElse(null))
                .portOfLoad(portOfLoadGeography.orElse(null))
                .portOfDischarge(portOfDischargeGeography.orElse(null))
                .contracts(getContractsMap(forecastDetails))
                .carriersValidity(getCarriersValidityMap(globalParticipantId, forecastDetails))
                .containerType(containerTypeService.getContainerType(containerType).orElse(null))
                .build();
    }

    private Optional<Geography> getPortGeography(Seaport seaport) {
        return Optional.ofNullable(seaport)
                .map(Seaport::getLocationId)
                .flatMap(geographyClient::getGeographyById);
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

    private Map<Integer, Boolean> getCarriersValidityMap(final Integer globalParticipantId,
                                                         final ForecastDetails forecastDetails) {
        final List<Integer> carrierIds = forecastDetails.getAllocationPreferences().stream()
                .map(AllocationPreference::getCarrierParticipantId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (!carrierIds.isEmpty()) {
            return networkParticipantServiceClient.verifyConnectionBetweenParticipants(
                    globalParticipantId,
                    CONNECTION_CARRIER_TYPE,
                    carrierIds
            );
        }
        return Collections.emptyMap();
    }
}
