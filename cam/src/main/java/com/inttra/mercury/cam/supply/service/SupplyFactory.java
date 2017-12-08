package com.inttra.mercury.cam.supply.service;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.auth.model.User;
import com.inttra.mercury.cam.core.model.Seaport;
import com.inttra.mercury.cam.core.service.AuditService;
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
    private final AuditService auditService;

    @Inject
    public SupplyFactory(AuditService auditService) {
        this.auditService = auditService;
    }

    public List<Supply> createSupplies(User user, MultiSupply multiSupply, MultiSupplyExternalData externalData) {
        List<RatedWeeklyQuantity> weeklyQuantities = multiSupply.getSupplies();
        SupplyDetails details = multiSupply.getDetails();
        details.setCarrierName(externalData.getCarrier().getName());
        details.setServiceName(externalData.getCarrierService().getName());
        details.setContractNumber(externalData.getContract().getContractNumber());
        return weeklyQuantities.stream().map(weeklyQty -> createSupply(user, details, externalData, weeklyQty))
                .collect(Collectors.toList());
    }


    private Supply createSupply(User user, SupplyDetails details, MultiSupplyExternalData data, RatedWeeklyQuantity ratedWeeklyQuantity) {
        Supply supply = new Supply();
        supply.setRateType(ratedWeeklyQuantity.getRateType());
        supply.setYearAndWeek(ratedWeeklyQuantity.getYearAndWeek());
        supply.setTeuQuantity(ratedWeeklyQuantity.getTeuQuantity());
        supply.setGlobalParticipantId(data.getGlobalParticipantId());
        supply.setAudit(auditService.generateAudit(supply, user));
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
