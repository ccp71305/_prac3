package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;
import com.inttra.mercury.cam.supply.model.SupplyHeaderMapper;
import com.inttra.mercury.cam.supply.persistence.SupplyHeaderKeyFactory;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class SupplyFactory {
    private final SupplyExternalDataCollector supplyExternalDataCollector;
    private final SupplyExternalDataValidator supplyExternalDataValidator;
    private final IdFactory idFactory;
    private final SupplyHeaderMapper supplyHeaderMapper;
    private final SupplyHeaderKeyFactory supplyHeaderKeyFactory;

    @Inject
    public SupplyFactory(
            SupplyExternalDataCollector supplyExternalDataCollector,
            SupplyExternalDataValidator supplyExternalDataValidator,
            IdFactory idFactory,
            SupplyHeaderMapper supplyHeaderMapper,
            SupplyHeaderKeyFactory supplyHeaderKeyFactory) {
        this.supplyExternalDataCollector = supplyExternalDataCollector;
        this.supplyExternalDataValidator = supplyExternalDataValidator;
        this.idFactory = idFactory;
        this.supplyHeaderMapper = supplyHeaderMapper;
        this.supplyHeaderKeyFactory = supplyHeaderKeyFactory;
    }

    public List<Supply> createSupplies(TenantContext tenantContext, MultiSupply multiSupply) {
        MultiSupplyExternalData externalData = externalData(tenantContext, multiSupply);

        SupplyDetails details = multiSupply.getDetails();
        details.setCarrierName(externalData.getCarrier().getName());
        details.setServiceName(externalData.getCarrierService().getName());
        details.setContractNumber(externalData.getContract().getContractNumber());

        return multiSupply.getSupplies().stream()
                .map(weeklyQty -> createSupply(details, externalData, weeklyQty))
                .peek(supply -> supply.setUniqueId(idFactory.get()))
                .peek(supply -> assignKeys(tenantContext, supply))
                .collect(Collectors.toList());
    }

    public Supply createSupply(TenantContext tenantContext, Supply supply) {
        assignKeys(tenantContext, supply);
        return supply;
    }

    private void assignKeys(TenantContext tenantContext, Supply supply) {
        if (supply.getUniqueId() == null) {
            supply.setUniqueId(idFactory.get());
        }

        supply.setHeaderHashKey(
                supplyHeaderKeyFactory.createHeaderHashKey(
                        tenantContext,
                        supplyHeaderMapper.toHeader(supply)));
    }

    private Supply createSupply(SupplyDetails details, MultiSupplyExternalData data, RatedWeeklyQuantity ratedWeeklyQuantity) {
        Supply supply = new Supply();
        supply.setRateType(ratedWeeklyQuantity.getRateType());
        supply.setYearAndWeek(ratedWeeklyQuantity.getYearAndWeek());
        supply.setTeuQuantity(ratedWeeklyQuantity.getTeuQuantity());
        supply.setGlobalParticipantId(data.getGlobalParticipantId());
        supply.setDetails(details);
        if (SupplyBy.PORT.equals(details.getSupplyBy())) {
            Optional<Seaport> seaportOptional = data.getSeaports().stream()
                    .filter(seaport -> seaport.getLocationId() == ratedWeeklyQuantity.getPortLocationId())
                    .findFirst();
            seaportOptional.ifPresent(supply::setPort);
        }
        return supply;
    }

    private MultiSupplyExternalData externalData(TenantContext tenantContext, MultiSupply multiSupply) {
        MultiSupplyExternalData externalData = supplyExternalDataCollector.collectData(tenantContext, multiSupply);
        supplyExternalDataValidator.validate(multiSupply, externalData);
        return externalData;
    }
}
