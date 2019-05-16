package com.inttra.mercury.cfast.dashboards.carrier.arguments;

import com.inttra.mercury.cfast.dashboards.carrier.model.ContractSummary;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.details.ContractPredicate;
import com.inttra.mercury.cfast.dashboards.carrier.predicate.details.SupplyAggregatePredicate;
import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import com.inttra.mercury.cfast.dashboards.core.supply.SupplyAggregate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.function.Predicate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public final class CarrierDetailsArguments {
    private int globalParticipantId;
    private int carrierId;
    private Integer serviceId;
    private LocalDate date;
    private ContractStatus contractStatus;
    private String tradeLane;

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
