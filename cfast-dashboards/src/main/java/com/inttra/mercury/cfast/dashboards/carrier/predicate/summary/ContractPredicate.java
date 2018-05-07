package com.inttra.mercury.cfast.dashboards.carrier.predicate.summary;

import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.function.Predicate;

@EqualsAndHashCode
public class ContractPredicate implements Predicate<LightContract> {
    private final ContractStatus contractStatus;
    private final LocalDate date;
    private final int getGlobalParticipantId;

    public ContractPredicate(ContractStatus contractStatus, LocalDate date, int getGlobalParticipantId) {
        this.contractStatus = contractStatus;
        this.date = date;
        this.getGlobalParticipantId = getGlobalParticipantId;
    }

    @Override
    public boolean test(LightContract contract) {
        final boolean hasValidDate = contractStatus == ContractStatus.ACTIVE ?
                contract.isActive(date) : contract.isFuture(date);
        return getGlobalParticipantId == contract.getGlobalParticipantId() && hasValidDate;
    }
}
