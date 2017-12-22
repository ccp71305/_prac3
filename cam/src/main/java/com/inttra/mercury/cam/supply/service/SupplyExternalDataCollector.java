package com.inttra.mercury.cam.supply.service;

import com.google.common.collect.ImmutableList;
import com.inttra.mercury.cam.contract.model.Contract;
import com.inttra.mercury.cam.contract.service.ContractService;
import com.inttra.mercury.cam.core.InttraSecurityContext;
import com.inttra.mercury.cam.core.exceptions.NetworkParticipantNotFoundException;
import com.inttra.mercury.cam.core.model.CarrierService;
import com.inttra.mercury.cam.core.model.Geography;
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
    private final InttraSecurityContext userContext;

    @Inject
    public SupplyExternalDataCollector(NetworkParticipantServiceClient networkParticipantServiceClient, CarrierServiceServiceClient serviceServiceClient, ContractService contractService, GeographyClient geographyClient, InttraSecurityContext userContext) {
        this.networkParticipantServiceClient = networkParticipantServiceClient;
        this.serviceServiceClient = serviceServiceClient;
        this.contractService = contractService;
        this.geographyClient = geographyClient;
        this.userContext = userContext;
    }

    public MultiSupplyExternalData collectData(MultiSupply multiSupply) throws NetworkParticipantNotFoundException {
        SupplyDetails details = multiSupply.getDetails();
        MultiSupplyExternalData data = new MultiSupplyExternalData();

        Integer companyId = userContext.getCompanyId();

        final Integer globalParticipantId = networkParticipantServiceClient.getGlobalParticipantId(companyId);
        data.setGlobalParticipantId(globalParticipantId);

        collectCarrier(details, data);
        collectContract(details, data);
        collectCarrierService(details, data);
        collectSeaports(multiSupply.getSupplies(), details, data);

        return data;
    }

    private void collectSeaports(List<RatedWeeklyQuantity> supplies, SupplyDetails details, MultiSupplyExternalData data) {
        List<Seaport> seaports = new ArrayList<>();
        if (SupplyBy.PORT.equals(details.getSupplyBy())) {
            supplies.forEach(supply -> populateSeaport(supply.getPortLocationId(), seaports));
        }
        data.setSeaports(seaports);
    }

    private void populateSeaport(Integer portLocationId, List<Seaport> seaports) {
        Optional<Geography> geographyOptional = geographyClient.getGeographyById(portLocationId);
        geographyOptional.ifPresent(geography -> {
            Seaport seaport = new Seaport();
            seaport.setPortName(geography.getFormattedName());
            seaport.setLocationId(geography.getLocationId());
            seaport.setCountryId(geography.getCountryId());
            seaport.setUnlocCode(geography.getUnLocode());
            seaports.add(seaport);
        });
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
