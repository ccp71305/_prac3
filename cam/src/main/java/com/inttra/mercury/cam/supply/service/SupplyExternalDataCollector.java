package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.LocationUtil;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.Location;
import com.inttra.mercury.cam.core.model.NetworkParticipant;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.external.CarrierServiceServiceClient;
import com.inttra.mercury.cam.core.service.external.GeographyClient;
import com.inttra.mercury.cam.core.service.external.NetworkParticipantServiceClient;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;

import javax.inject.Inject;
import javax.inject.Singleton;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Singleton
public class SupplyExternalDataCollector {
    private final NetworkParticipantServiceClient networkParticipantServiceClient;
    private final CarrierServiceServiceClient serviceServiceClient;
    private final ContractService contractService;
    private final GeographyClient geographyClient;

    @Inject
    public SupplyExternalDataCollector(NetworkParticipantServiceClient networkParticipantServiceClient, CarrierServiceServiceClient serviceServiceClient, ContractService contractService, GeographyClient geographyClient) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.serviceServiceClient = serviceServiceClient;
        this.contractService = contractService;
        this.geographyClient = geographyClient;
    }

    public MultiSupplyExternalData collectData(Integer inttraCompanyId, MultiSupply multiSupply) throws NetworkParticipantNotFoundException {
        SupplyDetails details = multiSupply.getDetails();
        MultiSupplyExternalData data = new MultiSupplyExternalData();

        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(inttraCompanyId);
        data.setGlobalParticipantId(globalParticipantId);

        collectCarrier(details, data);
        collectContract(details, data);
        collectCarrierService(details, data);
        collectSeaports(multiSupply, details, data);

        return data;
    }

    private void collectSeaports(MultiSupply multiSupply, SupplyDetails details, MultiSupplyExternalData data) {
        List<Seaport> seaports = new ArrayList<>();
        if (SupplyBy.PORT.equals(details.getSupplyBy())) {
            List<RatedWeeklyQuantity> supplies = multiSupply.getSupplies();
            for (RatedWeeklyQuantity each : supplies) {
                Optional<Location> locationOptional = geographyClient.getLocationById(each.getPortLocationId());
                locationOptional.ifPresent(location -> {
                    Seaport seaport = new Seaport();
                    seaport.setPortName(location.getStandardName());
                    seaport.setLocationId(location.getId());
                    Optional<String> unlocOptional = LocationUtil.getIdentifier(location, Location.UNLOCODE);
                    unlocOptional.ifPresent(seaport::setUnlocCode);
                    seaports.add(seaport);
                });
            }
        }
        data.setSeaports(seaports);
    }

    private void collectCarrierService(SupplyDetails details, MultiSupplyExternalData data) {
        Optional<CarrierService> carrierServiceOptional = serviceServiceClient.getServiceById(details.getServiceId());
        carrierServiceOptional.ifPresent(data::setCarrierService);
    }

    private void collectContract(SupplyDetails details, MultiSupplyExternalData data) {
        List<Contract> contractsByIds = contractService.getContractsByIds(ImmutableList.of(details.getContractId()));
        Optional<Contract> contractOptional = contractsByIds.stream().findFirst();
        contractOptional.ifPresent(data::setContract);
    }

    private void collectCarrier(SupplyDetails details, MultiSupplyExternalData data) {
        Optional<NetworkParticipant> carrierOptional = networkParticipantServiceClient.getNetworkParticipantById(details.getCarrierParticipantId());
        carrierOptional.ifPresent(data::setCarrier);
    }
}
