package com.inttra.mercury.cfast.dashboards.carrier.predicate;

import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.function.Predicate;

@EqualsAndHashCode
public class ContractSummaryContractPredicate implements Predicate<LightContract> {
    private final int globalParticipantId;
    private final int carrierId;
    private final LocalDate date;
    private final ContractStatus contractStatus;

    public ContractSummaryContractPredicate(int globalParticipantId, int carrierId, LocalDate date, ContractStatus contractStatus) {
        this.globalParticipantId = globalParticipantId;
        this.carrierId = carrierId;
        this.date = date;
        this.contractStatus = contractStatus;
    }

    @Override
    public boolean test(LightContract lightContract) {
        return globalParticipantId == lightContract.getGlobalParticipantId()
                && (contractStatus == ContractStatus.ACTIVE ? lightContract.isActive(date) : lightContract.isFuture(date))
                && lightContract.getCarrierParticipantId() == carrierId;
    }
}
