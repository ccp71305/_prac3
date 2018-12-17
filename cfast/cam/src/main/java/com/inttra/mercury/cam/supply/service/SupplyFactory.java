package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.atlantida.id.IdFactory;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.AuditFactory;
import com.inttra.mercury.cam.core.tenant.TenantContext;
import com.inttra.mercury.cam.supply.model.MultiSupply;
import com.inttra.mercury.cam.supply.model.MultiSupplyExternalData;
import com.inttra.mercury.cam.supply.model.RatedWeeklyQuantity;
import com.inttra.mercury.cam.supply.model.Supply;
import com.inttra.mercury.cam.supply.model.SupplyBy;
import com.inttra.mercury.cam.supply.model.SupplyDetails;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Singleton
public class SupplyFactory {
    private final AuditFactory auditFactory;
    private final SupplyExternalDataCollector supplyExternalDataCollector;
    private final SupplyExternalDataValidator supplyExternalDataValidator;
    private final IdFactory idFactory;

    @Inject
    public SupplyFactory(AuditFactory auditFactory, SupplyExternalDataCollector supplyExternalDataCollector, SupplyExternalDataValidator supplyExternalDataValidator, IdFactory idFactory) {
        this.auditFactory = auditFactory;
        this.supplyExternalDataCollector = supplyExternalDataCollector;
        this.supplyExternalDataValidator = supplyExternalDataValidator;
        this.idFactory = idFactory;
    }

    public List<Supply> createSupplies(TenantContext tenantContext, MultiSupply multiSupply) {
        final MultiSupplyExternalData externalData = supplyExternalDataCollector.collectData(tenantContext, multiSupply);
        supplyExternalDataValidator.validate(multiSupply, externalData);
        List<RatedWeeklyQuantity> weeklyQuantities = multiSupply.getSupplies();
        SupplyDetails details = multiSupply.getDetails();
        details.setCarrierName(externalData.getCarrier().getName());
        details.setServiceName(externalData.getCarrierService().getName());
        details.setContractNumber(externalData.getContract().getContractNumber());
        return weeklyQuantities.stream()
                .map(weeklyQty -> createSupply(details, externalData, weeklyQty))
                .peek(supply -> auditFactory.populate(tenantContext, supply))
                .peek(supply -> supply.setUniqueId(idFactory.get()))
                .collect(Collectors.toList());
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
}
