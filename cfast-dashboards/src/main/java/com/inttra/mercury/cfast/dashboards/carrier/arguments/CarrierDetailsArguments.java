package com.inttra.mercury.cfast.dashboards.carrier.arguments;

import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.details.ContractPredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.details.SupplyAggregatePredicate;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import lombok.Builder;
import lombok.Value;

import java.time.LocalDate;
import java.util.function.Predicate;

@Value
@Builder
public final class CarrierDetailsArguments {
    private final int globalParticipantId;
    private final int carrierId;
    private final Integer serviceId;
    private final LocalDate date;
    private final ContractStatus contractStatus;
    private final String tradeLane;

    public Predicate<LightContract> getContractsPredicate() {
        return new ContractPredicate(globalParticipantId, carrierId, date, contractStatus);
    }

    public Predicate<SupplyAggregate> getSupplyAggregatesPredicate() {
        return new SupplyAggregatePredicate(globalParticipantId, tradeLane, carrierId, serviceId);
    }

    public Predicate<ContractSummary> getServiceSuppliedOnlyPredicate() {
        return (contractSummary) -> serviceId == null || contractSummary.getSuppliedQty() != 0;
    }
}
