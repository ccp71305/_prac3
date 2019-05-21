package com.inttra.mercury.cfast.dashboards.carrier.predicate.summary;

import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Carrier Id in the predicate is nullable
 */
@EqualsAndHashCode
public class ContractPredicate implements Predicate<LightContract> {
    private final int getGlobalParticipantId;
    private final Integer carrierId;
    private final ContractStatus contractStatus;
    private final LocalDate date;

    public ContractPredicate(ContractStatus contractStatus, LocalDate date, int getGlobalParticipantId, Integer carrierId) {
        this.contractStatus = contractStatus;
        this.date = date;
        this.getGlobalParticipantId = getGlobalParticipantId;
        this.carrierId = carrierId;
    }

    @Override
    public boolean test(LightContract contract) {
        return getGlobalParticipantId == contract.getGlobalParticipantId()
                && hasContractStatus(contract)
                && (carrierId == null || Objects.equals(carrierId, contract.getCarrierParticipantId()));
    }

    private boolean hasContractStatus(LightContract lightContract) {
        if (contractStatus == null) {
            return true;
        }
        switch (contractStatus) {
            case ACTIVE:
                return lightContract.isActive(date);
            case EXPIRED:
                return lightContract.isExpired(date);
            case FUTURE:
                return lightContract.isFuture(date);
            default:
                return false;
        }
    }
}
