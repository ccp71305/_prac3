package com.inttra.mercury.cfast.dashboards.core.supply;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.inttra.mercury.cfast.dashboards.config.Bindings;
import com.inttra.mercury.cfast.dashboards.core.tenant.TenantContext;
import com.inttra.mercury.cfast.dashboards.framework.Store;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static java.util.Comparator.comparingInt;
import static java.util.stream.Collectors.toList;

@Singleton
public class LightSupplyService {
    private final Store<String, LightSupply> semiAggrSupplyStore;

    @Inject
    public LightSupplyService(@Bindings.SemiAggrSupplyStore Store<String, LightSupply> semiAggrSupplyStore) {
        this.semiAggrSupplyStore = semiAggrSupplyStore;
    }

    public List<LightSupply> getSuppliesBy(TenantContext tenantContext, Predicate<LightSupply> filter) {
        return semiAggrSupplyStore
                .query(filter.and(tenantContext))
                .stream()
                .sorted(comparingInt(LightSupply::getQty).reversed())
                .collect(toList());
    }

    public List<LightSupply> getSuppliesBy(int globalParticipantId, int carrierId, String contractId, String tradeLane, Integer serviceId) {
        return semiAggrSupplyStore
                .query(lightSupply ->
                        lightSupply.getGlobalParticipantId() == globalParticipantId
                                && lightSupply.getCarrierParticipantId() == carrierId
                                && lightSupply.getContractId().equals(contractId)
                                && (serviceId == null || serviceId == lightSupply.getServiceId())
                                && (tradeLane == null || lightSupply.getTradeLane().equals(tradeLane)))
                .stream()
                .sorted(comparingInt(LightSupply::getQty).reversed())
                .collect(toList());
    }

    public Optional<LightSupply> getSupplyBy(int globalParticipantId, int carrierId, String contractId, String tradeLane) {
        return getSuppliesBy(globalParticipantId, carrierId, contractId, tradeLane, null)
                .stream()
                .findFirst();
    }
}
