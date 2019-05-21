package com.inttra.mercury.cfast.dashboards.carrier.predicate.details;

import com.inttra.mercury.cfast.dashboards.core.contract.ContractStatus;
import com.inttra.mercury.cfast.dashboards.core.contract.LightContract;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.function.Predicate;

/**
 * Carrier Id in the predicate is never null (path param)
 */
@EqualsAndHashCode
public class ContractPredicate implements Predicate<LightContract> {
    private final int globalParticipantId;
    private final int carrierId;
    private final ContractStatus contractStatus;
    private final LocalDate date;

    public ContractPredicate(int globalParticipantId, int carrierId, LocalDate date, ContractStatus contractStatus) {
        this.globalParticipantId = globalParticipantId;
        this.carrierId = carrierId;
        this.date = date;
        this.contractStatus = contractStatus;
    }

    @Override
    public boolean test(LightContract lightContract) {
        return globalParticipantId == lightContract.getGlobalParticipantId()
                && hasContractStatus(lightContract)
                && lightContract.getCarrierParticipantId() == carrierId;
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
